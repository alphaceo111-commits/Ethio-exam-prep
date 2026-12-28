const fs=require('fs'),vm=require('vm');
const ctx={window:{}};vm.runInNewContext(fs.readFileSync(__dirname+'/../assets/papers.js','utf8'),ctx);
const years=ctx.window.ETHIO_PAPER_YEARS;
const expected=[[2018,2026,45,9,3632],[2017,2025,29,9,2042],[2016,2024,28,10,2064]];
if(years.length!==3)throw Error(`Expected 3 year collections, got ${years.length}`);
years.forEach((y,i)=>{const e=expected[i];if([y.ec,y.gc,y.papers,y.subjects,y.questions].some((v,j)=>v!==e[j]))throw Error(`Incorrect year metadata for ${y.ec}`);if(y.subjectsList.length!==y.subjects)throw Error(`Subject count mismatch for ${y.ec}`);if(!/^https:\/\/temari\.et\//.test(y.url))throw Error('Unsafe paper source URL');});
if(years.some(y=>y.ec===2019))throw Error('2019 EC must not be listed');
console.log('PASS: 2016–2018 EC catalogue, 102 papers, 9–10 subjects/year, 7,738 questions and no unreleased 2019 EC.');