import fs from 'node:fs';
import { createHash } from 'node:crypto';

// Keep the module graph on one release even when a CDN still has the previous JS.
const hash = createHash('sha256');
for (const file of fs.readdirSync('src', { recursive: true }).sort()) {
  if (fs.statSync('src/' + file).isFile()) hash.update(file).update('\0').update(fs.readFileSync('src/' + file));
}
const sourceDir = 'src-' + hash.digest('hex').slice(0, 16);
fs.rmSync('dist', { recursive: true, force: true });
fs.mkdirSync('dist');
fs.cpSync('src', 'dist/' + sourceDir, { recursive: true });
fs.cpSync('public', 'dist/public', { recursive: true });
const html = fs.readFileSync('index.html', 'utf8').replaceAll('./src/', './' + sourceDir + '/');
fs.writeFileSync('dist/index.html', html);
console.log('Static site ready: dist/ (' + sourceDir + ')');
