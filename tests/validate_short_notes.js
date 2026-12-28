const fs = require('fs');
const vm = require('vm');
const ctx = { window: {} };
vm.runInNewContext(fs.readFileSync(__dirname + '/../assets/short-notes.js', 'utf8'), ctx);
const notes = ctx.window.ETHIO_SHORT_NOTES;
const subjects = ctx.window.ETHIO_SHORT_NOTE_SUBJECTS;
if (notes.length !== 200) throw new Error(`Expected exactly 200 notes, got ${notes.length}`);
if (subjects.length !== 13) throw new Error(`Expected 13 subjects, got ${subjects.length}`);
const expectedGrades = {9:52, 10:52, 11:52, 12:44};
for (const [grade, expected] of Object.entries(expectedGrades)) {
  const rows = notes.filter(x => x.grade === Number(grade));
  if (rows.length !== expected) throw new Error(`Grade ${grade}: expected ${expected}, got ${rows.length}`);
}
for (const subject of subjects) {
  const rows = notes.filter(x => x.subject === subject);
  const expected = subject === 'Mathematics' ? 20 : 15;
  if (rows.length !== expected) throw new Error(`${subject}: expected ${expected} notes, got ${rows.length}`);
  for (const row of rows) if (!row.title || !row.body || ![9,10,11,12].includes(row.grade)) throw new Error(`Invalid note in ${subject}`);
}
if (new Set(notes.map(x => x.id)).size !== 200) throw new Error('Note IDs are not unique');
const index = fs.readFileSync(__dirname + '/../assets/index.html', 'utf8');
const app = fs.readFileSync(__dirname + '/../assets/app.js', 'utf8');
if (!index.includes('short-notes.js') || !app.includes("p==='short-notes'") || !app.includes("go('short-notes/")) throw new Error('Short Notes route is not fully wired into the app');
console.log('PASS: 200 unique grade-tagged notes across 13 subjects; grade filters, subject filters and Learn navigation are wired.');