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
