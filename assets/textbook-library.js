/* ETHIO EXAM PREP: Grade 9–12 textbook catalogue UI. Source PDFs remain hosted by the linked provider. */
(function(){
 'use strict';
 const app=document.getElementById('app');if(!app)return;
 let lastHash='';
 const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
 function draw(){
  const parts=location.hash.replace(/^#/,'').split('/');
  if(parts[0]!=='textbooks') {const old=app.querySelector('.ethio-textbook-library');if(old)old.remove();lastHash=location.hash;return;}
  const all=window.ETHIO_TEXTBOOKS||{};const requested=Number(parts[1]);const grade=[9,10,11,12].includes(requested)?requested:9;
  const existing=app.querySelector('.ethio-textbook-library');if(existing&&lastHash===location.hash)return;
  if(existing)existing.remove();
  const section=document.createElement('section');section.className='ethio-textbook-library';section.setAttribute('aria-label','Grade 9 to 12 textbooks');
  section.innerHTML='<h2>Grade 9–12 Textbook Library</h2><p>Choose your grade, search by subject, then open the provider-hosted textbook PDF page. Internet is required for the first download.</p>'+
   '<div class="ethio-textbook-grades" role="group" aria-label="Choose grade">'+[9,10,11,12].map(g=>'<button type="button" data-grade="'+g+'" class="'+(g===grade?'active':'')+'" aria-pressed="'+(g===grade)+'">Grade '+g+'</button>').join('')+'</div>'+
   '<input class="ethio-textbook-search" type="search" placeholder="Search this grade’s textbooks…" aria-label="Search textbooks">'+
   '<div class="ethio-textbook-count" aria-live="polite"></div><div class="ethio-textbook-grid"></div>'+
   '<p class="ethio-textbook-source">Source: EthiopiaTemari. Its catalogue states that listed textbooks are sourced from the Ethiopian Ministry of Education. Titles and availability may change at the source.</p>';
  app.appendChild(section);
  const search=section.querySelector('input'),count=section.querySelector('.ethio-textbook-count'),grid=section.querySelector('.ethio-textbook-grid');
  function paint(g,q){const books=all[g]||[],filtered=books.filter(b=>b[0].toLowerCase().includes(q.toLowerCase()));count.textContent=filtered.length+' of '+books.length+' listed textbooks · Grade '+g;grid.innerHTML=filtered.map(([name,slug,size])=>'<a class="ethio-book-card" href="https://ethiopiatemari.com/subject/textbook-detail?slug='+encodeURIComponent(slug)+'" target="_blank" rel="noopener noreferrer"><span class="ethio-book-icon" aria-hidden="true">📘</span><span class="ethio-book-info"><strong>'+esc(name)+'</strong><small>Grade '+g+' · PDF · '+esc(size)+'</small></span><span class="ethio-book-open">OPEN PDF ↗</span></a>').join('')||'<div class="ethio-textbook-empty">No textbook matches this search in Grade '+g+'.</div>';}
  section.querySelectorAll('[data-grade]').forEach(button=>button.addEventListener('click',()=>{location.hash='textbooks/'+button.dataset.grade;}));
  search.addEventListener('input',()=>paint(grade,search.value));paint(grade,'');lastHash=location.hash;
 }
 const observer=new MutationObserver(()=>{if(location.hash.startsWith('#textbooks/')){const section=app.querySelector('.ethio-textbook-library');if(!section)draw();}});
 observer.observe(app,{childList:true,subtree:true});window.addEventListener('hashchange',()=>{lastHash='';setTimeout(draw,0);});draw();
})();
