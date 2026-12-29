/* ETHIO EXAM PREP — YouTube embedded lesson player.
   Uses only the exact video IDs already present in videos.js. */
(function(){
 'use strict';
 const app=document.getElementById('app');if(!app)return;
 const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
 const validId=id=>/^[A-Za-z0-9_-]{11}$/.test(id);
 function player(id,title){if(!validId(id))return '<p class="ethio-video-error">This video link is invalid.</p>';return '<div class="ethio-video-frame"><iframe src="https://www.youtube-nocookie.com/embed/'+encodeURIComponent(id)+'?playsinline=1&rel=0" title="'+esc(title)+'" loading="lazy" referrerpolicy="strict-origin-when-cross-origin" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe></div>';}
 let activeId='';
 function draw(){
  const old=app.querySelector('.ethio-video-embed');if(old)old.remove();
  const parts=location.hash.replace(/^#/,'').split('/');if(parts[0]!=='videos'&&parts[0]!=='video')return;
  const data=window.ETHIO_VIDEOS||{verified:[],channel:'https://www.youtube.com/'},verified=(data.verified||[]).filter(v=>validId(v.id));
  const section=document.createElement('section');section.className='ethio-video-embed';
  if(parts[0]==='video'){
   const v=verified.find(x=>x.id===parts[1]);
   section.innerHTML=v?'<div class="ethio-video-heading"><span>NOW PLAYING</span><h2>'+esc(v.title)+'</h2><p>Grade '+v.grade+' · '+esc(v.subject)+' · '+esc(v.topic)+'</p></div>'+player(v.id,v.title)+'<a class="ethio-video-back" href="#videos/'+v.grade+'/'+encodeURIComponent(v.subject)+'">← Back to video lessons</a>':'<p>Video not found in the lesson catalogue.</p>';
  }else{
   const grade=[9,10,11,12].includes(Number(parts[1]))?Number(parts[1]):9,subjects=[...new Set(verified.filter(v=>v.grade===grade).map(v=>v.subject))],subject=decodeURIComponent(parts[2]||subjects[0]||'Mathematics'),matches=verified.filter(v=>v.grade===grade&&v.subject.toLowerCase()===subject.toLowerCase()),chosen=matches.find(v=>v.id===activeId)||matches[0];
   const subjectButtons=subjects.map(s=>'<a class="ethio-video-chip '+(s.toLowerCase()===subject.toLowerCase()?'active':'')+'" href="#videos/'+grade+'/'+encodeURIComponent(s)+'">'+esc(s)+'</a>').join('');
   section.innerHTML='<div class="ethio-video-heading"><span>ETHIO EXAM PREP · VIDEO CLASSROOM</span><h2>Watch and learn</h2><p>Grade '+grade+' · '+esc(subject)+'</p></div><div class="ethio-video-grades">'+[9,10,11,12].map(g=>'<a class="ethio-video-chip '+(g===grade?'active':'')+'" href="#videos/'+g+'">Grade '+g+'</a>').join('')+'</div><div class="ethio-video-subjects">'+(subjectButtons||'<span class="ethio-video-muted">No verified video subjects listed for this grade yet.</span>')+'</div>'+
    (chosen?'<div class="ethio-video-now"><div class="ethio-video-title"><strong>'+esc(chosen.title)+'</strong><small>'+esc(chosen.topic)+'</small></div>'+player(chosen.id,chosen.title)+'</div><div class="ethio-video-list"><h3>More lessons</h3>'+matches.map(v=>'<button type="button" class="ethio-video-item '+(v.id===chosen.id?'active':'')+'" data-video-id="'+v.id+'"><span>▶</span><span><strong>'+esc(v.title)+'</strong><small>'+esc(v.topic)+'</small></span></button>').join('')+'</div>':'<div class="ethio-video-empty"><strong>More lessons are being added.</strong><p>Search YouTube for a grade-specific chapter or topic.</p></div>')+
    '<form class="ethio-video-search"><label for="ethioVideoQuery">Find another lesson</label><div><input id="ethioVideoQuery" type="search" placeholder="e.g. Unit 2: Functions" required><button type="submit">Search YouTube ↗</button></div></form><a class="ethio-video-channel" href="'+esc(data.channel||'https://www.youtube.com/')+'">Visit GlobeDock Academy on YouTube ↗</a><p class="ethio-video-note">Video playback is provided by YouTube. Internet connection is required. YouTube availability, ads and playback restrictions may apply.</p>';
   section.addEventListener('click',e=>{const b=e.target.closest('[data-video-id]');if(!b)return;activeId=b.dataset.videoId;draw();});
   section.querySelector('.ethio-video-search')?.addEventListener('submit',e=>{e.preventDefault();const q=document.getElementById('ethioVideoQuery')?.value.trim();if(q)location.href='https://www.youtube.com/results?search_query='+encodeURIComponent('Grade '+grade+' '+subject+' Ethiopia new curriculum '+q);});
  }
  app.appendChild(section);
 }
 const observer=new MutationObserver(()=>{if(['videos','video'].includes(location.hash.replace(/^#/,'').split('/')[0])&&!app.querySelector('.ethio-video-embed'))draw();});
 observer.observe(app,{childList:true,subtree:true});window.addEventListener('hashchange',()=>{activeId='';setTimeout(draw,0);});draw();
})();