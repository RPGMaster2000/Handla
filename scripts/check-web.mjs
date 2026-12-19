import assert from 'node:assert/strict';
import fs from 'node:fs';
import vm from 'node:vm';

// GitHub Pages and Capacitor must ship the same web app.
const web = fs.readFileSync(new URL('../index.html', import.meta.url), 'utf8');
const android = fs.readFileSync(new URL('../www/index.html', import.meta.url), 'utf8');
assert.equal(web, android, 'index.html and www/index.html differ');

// Parse only: never execute application code, use storage or call Primat.
const scripts = [...web.matchAll(/<script>([\s\S]*?)<\/script>/gi)];
assert.equal(scripts.length, 1, 'Expected one inline application script');
new vm.Script(scripts[0][1], { filename: 'index.html (inline JavaScript)' });
console.log('Web copies match; inline JavaScript syntax is valid.');

// Kör appens riktiga tolkning utan DOM, nätverk eller sparade användardata.
const source = scripts[0][1];
function section(start, end) {
  const from = source.indexOf(start);
  const to = source.indexOf(end, from);
  assert.ok(from >= 0 && to > from, 'Parserns testgränser måste finnas kvar');
  return source.slice(from, to);
}
const context = vm.createContext({localStorage: {getItem: () => null}});
vm.runInContext(
  section('// ===== Varukategorier', 'const icons=') +
  section('function smsChunks(', 'function renderImport(') +
  section('function auditWord(', 'function renderImportAudit('),
  context
);

function parse(text) {
  return JSON.parse(JSON.stringify(context.parseText(text)));
}
function rows(text) {
  return parse(text).map(({name,qty,note}) => [name,qty,note]);
}

const seasonal = 'Pepparkakshus och deko Morötter  Pasta till gratäng Flingor  Kaffe Jordgubbsaylt\nBlöjor Päron Massa potatis Gullök  Blåbärssoppa Fruktsoppa';
const expected = [
  ['Pepparkakshus och dekoration','',''],
  ['Morötter','',''],
  ['Pasta','','till gratäng'],
  ['Flingor','',''],
  ['Kaffe','',''],
  ['Jordgubbssylt','',''],
  ['Blöjor','',''],
  ['Päron','',''],
  ['Potatis','mycket',''],
  ['Gul lök','',''],
  ['Blåbärssoppa','',''],
  ['Fruktsoppa','',''],
];
assert.deepEqual(rows(seasonal), expected);
assert.deepEqual(rows(seasonal.replace(/\s+/g,' ')), expected);
const preview = parse(seasonal);
assert.equal(context.auditImport(seasonal, preview).unmatched.length, 0,
  'Kända rättelser ska räknas som samma ord i Avstämning');
preview[5].selected = false;
assert.ok(context.auditImport(seasonal, preview).unmatched.includes('Jordgubbsaylt'),
  'Avstämning ska fortfarande visa att den avvalda varan saknas');
assert.deepEqual(rows('2 kg äpplen 1 kg päron; mjölk 2 l om bra datum; pasta och mjölk'), [
  ['Äpplen','2 kg',''],['Päron','1 kg',''],['Mjölk','2 l','om bra datum'],['Pasta','',''],['Mjölk','',''],
]);
assert.deepEqual(rows('Risgröt x flera om bra datum; ost på bröd; pasta med ost'), [
  ['Risgröt','flera','om bra datum'],['Ost','','på bröd'],['Pasta','','med ost'],
]);
assert.deepEqual(rows('Te Bingolottos Fruktsoppa'), [['Te','',''],['Bingolotter','',''],['Fruktsoppa','','']]);
assert.equal(parse('ingen mjölk')[0].selected, false);
assert.equal(parse('okänd present')[0].uncertain, true);
console.log('SMS-import: varugränser, mängder, anteckningar och Avstämning passerade.');
