// Junta index.html, styles.css, app.js y la fuente en un solo archivo,
// para mandarlo al teléfono y abrirlo sin servidor.
// Uso: node prototipo/empaquetar.js
const fs = require('fs');
const path = require('path');

const dir = __dirname;
const read = (f) => fs.readFileSync(path.join(dir, f), 'utf8');

const font = fs.readFileSync(path.join(dir, 'fonts/geist-latin-var.woff2')).toString('base64');
const css = read('styles.css').replace('url("fonts/geist-latin-var.woff2")', `url("data:font/woff2;base64,${font}")`);
const js = read('app.js');

const html = read('index.html')
  .replace('<link rel="stylesheet" href="styles.css">', () => `<style>\n${css}</style>`)
  .replace('<script src="app.js"></script>', () => `<script>\n${js}</script>`);

const out = path.join(dir, 'isiteki-telefono.html');
fs.writeFileSync(out, html);
console.log(`Listo: ${out} (${Math.round(html.length / 1024)} KB)`);
