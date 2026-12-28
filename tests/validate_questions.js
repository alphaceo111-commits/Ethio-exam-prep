const fs=require('fs'),vm=require('vm');
const source=fs.readFileSync(__dirname+'/../assets/questions.js','utf8')+'\n;globalThis.__bank=BANK;';
const ctx={};vm.createContext(ctx);vm.runInContext(source,ctx);
const bank=ctx.__bank;let count=0;
for(const [subject,items] of Object.entries(bank)){
 if(!Array.isArray(items)||!items.length)throw Error('Empty subject: '+subject);
 for(const [i,q] of items.entries()){
  if(!Array.isArray(q)||q.length!==3||typeof q[0]!=='string'||!Array.isArray(q[1])||q[1].length!==4||!Number.isInteger(q[2])||q[2]<0||q[2]>3)throw Error(`Invalid question ${subject} #${i+1}`);
  count++;
 }
}
console.log(`PASS: ${Object.keys(bank).length} subjects; ${count} practice questions have valid structure.`);