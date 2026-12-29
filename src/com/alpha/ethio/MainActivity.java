package com.alpha.ethio;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.DownloadListener;
import android.app.DownloadManager;
import android.net.Uri;
import android.os.Environment;
import android.webkit.URLUtil;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.ByteBuffer;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public class MainActivity extends Activity {
  private WebView w;
  private final ExecutorService network = Executors.newSingleThreadExecutor();
  private final Handler main = new Handler(Looper.getMainLooper());
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.getSettings().setAllowFileAccess(true);
    w.getSettings().setAllowContentAccess(false);
    w.setWebViewClient(new WebViewClient());
    w.setDownloadListener(new DownloadListener() {
      @Override public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
        try {
          if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) throw new Exception("Unsupported download link");
          DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
          String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
          if (!fileName.toLowerCase().endsWith(".pdf") && (mimeType == null || !mimeType.toLowerCase().contains("pdf"))) fileName = fileName + ".pdf";
          request.setTitle(fileName);
          request.setDescription("ETHIO EXAM PREP textbook download");
          request.setMimeType("application/pdf");
          request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
          request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "EthioExamPrep/" + fileName);
          request.setAllowedOverMetered(true);
          request.setAllowedOverRoaming(false);
          DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
          manager.enqueue(request);
          Toast.makeText(MainActivity.this, "Downloading textbook. Find it in Downloads / EthioExamPrep.", Toast.LENGTH_LONG).show();
        } catch (Exception e) { Toast.makeText(MainActivity.this, "Could not start download: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
      }
    });
    w.setBackgroundColor(0xff061c66);
    w.addJavascriptInterface(new SupabaseBridge(), "EthioNative");
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
  }
  // National ID is encrypted on-device. Only ciphertext is persisted in private app storage.
  private static final String ID_PREFS = "ethio_private_identity";
  private static final String ID_VALUE = "national_id_ciphertext";
  private static final String ID_KEY_ALIAS = "ethio_exam_prep_national_id_v1";

  private SecretKey getOrCreateIdentityKey() throws Exception {
    KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
    keyStore.load(null);
    java.security.Key existing = keyStore.getKey(ID_KEY_ALIAS, null);
    if (existing instanceof SecretKey) return (SecretKey) existing;
    KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
    generator.init(new KeyGenParameterSpec.Builder(ID_KEY_ALIAS,
      KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
      .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
      .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
      .setKeySize(256).setRandomizedEncryptionRequired(true).build());
    return generator.generateKey();
  }

  public class SupabaseBridge {
    @JavascriptInterface public boolean saveNationalId(String nationalId) {
      try {
        if (nationalId == null) return false;
        String value = nationalId.trim();
        if (value.length() < 6 || value.length() > 40) return false;
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateIdentityKey());
        byte[] encrypted = cipher.doFinal(value.getBytes("UTF-8"));
        byte[] iv = cipher.getIV();
        ByteBuffer payload = ByteBuffer.allocate(4 + iv.length + encrypted.length);
        payload.putInt(iv.length); payload.put(iv); payload.put(encrypted);
        String encoded = Base64.encodeToString(payload.array(), Base64.NO_WRAP);
        return getSharedPreferences(ID_PREFS, MODE_PRIVATE).edit().putString(ID_VALUE, encoded).commit();
      } catch (Exception e) { return false; }
    }

    @JavascriptInterface public String getNationalId() {
      try {
        String encoded = getSharedPreferences(ID_PREFS, MODE_PRIVATE).getString(ID_VALUE, null);
        if (encoded == null) return "";
        ByteBuffer payload = ByteBuffer.wrap(Base64.decode(encoded, Base64.NO_WRAP));
        int ivLength = payload.getInt();
        if (ivLength < 12 || ivLength > 16 || payload.remaining() <= ivLength) return "";
        byte[] iv = new byte[ivLength]; payload.get(iv);
        byte[] encrypted = new byte[payload.remaining()]; payload.get(encrypted);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateIdentityKey(), new GCMParameterSpec(128, iv));
        return new String(cipher.doFinal(encrypted), "UTF-8");
      } catch (Exception e) { return ""; }
    }

    @JavascriptInterface public boolean clearNationalId() {
      return getSharedPreferences(ID_PREFS, MODE_PRIVATE).edit().remove(ID_VALUE).commit();
    }

    @JavascriptInterface public void request(final String address, final String method, final String body,
      final String token, final String prefer, final String apiKey, final String callbackId) {
      network.execute(() -> {
        HttpURLConnection c = null; int code = 0; String response = "";
        try {
          URL u = new URL(address);
          if (!"https".equalsIgnoreCase(u.getProtocol()) || !u.getHost().endsWith(".supabase.co")) throw new Exception("Only HTTPS Supabase project endpoints are permitted.");
          c = (HttpURLConnection)u.openConnection(); c.setRequestMethod(method); c.setConnectTimeout(15000); c.setReadTimeout(20000);
          c.setRequestProperty("apikey", apiKey); c.setRequestProperty("Content-Type", "application/json"); c.setRequestProperty("Accept", "application/json");
          if (token != null && token.length() > 0) c.setRequestProperty("Authorization", "Bearer " + token);
          if (prefer != null && prefer.length() > 0) c.setRequestProperty("Prefer", prefer);
          if (body != null && body.length() > 0 && !"GET".equals(method) && !"HEAD".equals(method)) { c.setDoOutput(true); byte[] bytes=body.getBytes("UTF-8"); try(OutputStream os=c.getOutputStream()){os.write(bytes);} }
          code=c.getResponseCode(); InputStream in=(code>=200&&code<400)?c.getInputStream():c.getErrorStream();
          if(in!=null){StringBuilder out=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"))){String line;while((line=r.readLine())!=null)out.append(line);}response=out.toString();}
        } catch(Exception e){code=0;try{response=new JSONObject().put("message",e.getMessage()==null?"Network error":e.getMessage()).toString();}catch(Exception ignored){response="{\"message\":\"Network error\"}";}}
        finally { if(c!=null)c.disconnect(); }
        final int resultCode=code; final String result=response;
        main.post(() -> { if(w!=null) w.evaluateJavascript("window.__ethioPending&&window.__ethioPending["+JSONObject.quote(callbackId)+"]("+resultCode+","+JSONObject.quote(result)+")",null); });
      });
    }
  }
  @Override public void onBackPressed(){ if(w!=null&&w.canGoBack())w.goBack(); else super.onBackPressed(); }
  @Override protected void onDestroy(){super.onDestroy();network.shutdownNow();}
}