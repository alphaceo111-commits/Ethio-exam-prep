const fs = require('fs');
const vm = require('vm');
const ctx = { window: {} };
vm.runInNewContext(fs.readFileSync(__dirname + '/../assets/textbooks.js', 'utf8'), ctx);
const books = ctx.window.ETHIO_TEXTBOOKS;
const expected = {9:10, 10:11, 11:5, 12:8};
for (const [grade, count] of Object.entries(expected)) {
  if (!books[grade] || books[grade].length !== count) throw new Error(`Grade ${grade}: expected ${count} books`);
  for (const [name, slug, size] of books[grade]) if (!name || !slug || !/^\d+\.\d+ MB$/.test(size)) throw new Error(`Invalid book record in grade ${grade}`);
}
const total = Object.values(books).reduce((n, x) => n + x.length, 0);
if (total !== 34) throw new Error(`Expected 34 records, got ${total}`);
console.log(`PASS: ${total} textbook records (Grades 9:10, 10:11, 11:5, 12:8).`);