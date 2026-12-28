const fs=require('fs'),vm=require('vm');
const ctx={window:{}};vm.createContext(ctx);
vm.runInContext(fs.readFileSync(__dirname+'/../assets/textbooks.js','utf8'),ctx);
vm.runInContext(fs.readFileSync(__dirname+'/../assets/videos.js','utf8'),ctx);
const videos=ctx.window.ETHIO_VIDEOS.verified;
if(!ctx.window.ETHIO_VIDEOS.channel.includes('globedockacademy'))throw Error('Official channel missing');
if(videos.length<8)throw Error('Expected expanded verified video catalogue');
for(const v of videos){if(![9,10,11,12].includes(v.grade)||!v.subject||!/^[\w-]{11}$/.test(v.id))throw Error('Invalid video record: '+JSON.stringify(v));}
for(const g of [9,10,11,12]){const subjects=ctx.window.ETHIO_TEXTBOOKS[g].map(x=>x[0]);if(!subjects.length)throw Error('Missing subjects for grade '+g);}
console.log(`PASS: ${videos.length} verified embedded videos; all four grade catalogues available (${[9,10,11,12].map(g=>'G'+g+':'+ctx.window.ETHIO_TEXTBOOKS[g].length).join(', ')}).`);