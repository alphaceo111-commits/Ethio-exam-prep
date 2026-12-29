const fs = require('fs');
const vm = require('vm');
const ctx = { window: {} };
vm.runInNewContext(fs.readFileSync(__dirname + '/../assets/textbooks.js', 'utf8'), ctx);
const books = ctx.window.ETHIO_TEXTBOOKS;
const expected = {9:10, 10:11, 11:5, 12:8};
for (const [grade, count] of Object.entries(expected)) {
  if (!books[grade] || books[grade].length !== count) throw new Error(`Grade ${grade}: expected ${count} books`);
  for (const [name, slug, size] of books[grade]) if (!name || !/^[a-z0-9-]+$/.test(slug) || !/^\d+\.\d+ MB$/.test(size)) throw new Error(`Invalid book record in grade ${grade}`);
}
const total = Object.values(books).reduce((n, x) => n + x.length, 0);
if (total !== 34) throw new Error(`Expected 34 records, got ${total}`);
const slugs = Object.values(books).flat().map(x => x[1]);
if (new Set(slugs).size !== slugs.length) throw new Error('Duplicate textbook slug');
const ui = fs.readFileSync(__dirname + '/../assets/textbook-library.js', 'utf8');
const html = fs.readFileSync(__dirname + '/../assets/index.html', 'utf8');
const css = fs.readFileSync(__dirname + '/../assets/textbooks.css', 'utf8');
if (!ui.includes('ethiopiatemari.com/subject/textbook-detail?slug=') || !ui.includes('data-grade') || !ui.includes("addEventListener('input'")) throw new Error('Textbook detail links, grade selector or search filter missing');
if (!html.includes('textbook-library.js') || !html.includes('textbooks.css')) throw new Error('Textbook UI assets are not loaded by the app');
if (!css.includes('.ethio-book-card') || !css.includes('.ethio-textbook-grades')) throw new Error('Responsive textbook styles missing');
console.log(`PASS: ${total} Grade 9–12 textbook records, unique source slugs, grade filtering, search, and PDF source links.`);