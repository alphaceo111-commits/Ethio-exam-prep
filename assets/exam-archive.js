/* Runtime copy update for the expanded verified Grade 12 paper archive.
   app.js is restored from its compressed build source, so keep this patch external. */
(function(){
 'use strict';
 const root=document.getElementById('app');if(!root)return;
 const replacements=[
  ['2016–2018 E.C. collection','2012–2018 E.C. collection'],
  ['102 listed papers • 9–10 subjects per year • answer keys and worked explanations available from the source.','154 listed papers • 8–10 subjects per year • 11,447 questions with answers and worked explanations.'],
  ['2019 E.C. is not included: it has not been released.','2019 E.C. is not yet included because no verified paper collection is available. 2020–2026 E.C. are future exam years.']
 ];
 function patch(){
  const walker=document.createTreeWalker(root,NodeFilter.SHOW_TEXT);let n;
  while((n=walker.nextNode())){
   let value=n.nodeValue;
   for(const [from,to] of replacements)if(value.includes(from))value=value.replace(from,to);
   if(value!==n.nodeValue)n.nodeValue=value;
  }
 }
 new MutationObserver(patch).observe(root,{childList:true,subtree:true,characterData:true});
 patch();
 window.addEventListener('hashchange',()=>setTimeout(patch,0));
})();