#!/usr/bin/env node

/**
 * Minimal Node.js static-file server for the VibeGo Logistics demo frontend.
 *
 * Serves:
 *   /              → demo/index.html
 *   /sdk/*         → sdk/dist/*  (the built SDK bundle)
 *   /demo/*        → demo/*      (any other demo assets)
 *
 * Usage:
 *   node demo/server.js              # defaults to port 3000
 *   PORT=4000 node demo/server.js    # custom port
 */

const http = require('http');
const fs   = require('fs');
const path = require('path');

const PORT = parseInt(process.env.PORT || '3000', 10);
const PROJECT_ROOT = path.resolve(__dirname, '..');

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js':   'application/javascript; charset=utf-8',
  '.mjs':  'application/javascript; charset=utf-8',
  '.css':  'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png':  'image/png',
  '.jpg':  'image/jpeg',
  '.svg':  'image/svg+xml',
  '.ico':  'image/x-icon',
};

function getMime(filePath) {
  const ext = path.extname(filePath).toLowerCase();
  return MIME_TYPES[ext] || 'application/octet-stream';
}

function serveFile(res, filePath) {
  fs.stat(filePath, (err, stats) => {
    if (err || !stats.isFile()) {
      res.writeHead(404, { 'Content-Type': 'text/plain' });
      res.end('404 Not Found');
      return;
    }
    res.writeHead(200, { 'Content-Type': getMime(filePath) });
    fs.createReadStream(filePath).pipe(res);
  });
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url, `http://localhost:${PORT}`);
  let pathname = decodeURIComponent(url.pathname);

  // Root → serve index.html
  if (pathname === '/' || pathname === '/index.html') {
    return serveFile(res, path.join(__dirname, 'index.html'));
  }

  // /sdk/* → serve from <project_root>/sdk/dist/*
  if (pathname.startsWith('/sdk/')) {
    const sdkPath = path.join(PROJECT_ROOT, 'sdk', 'dist', pathname.slice('/sdk/'.length));
    return serveFile(res, sdkPath);
  }

  // Anything else → try to serve from demo/ directory
  const localPath = path.join(__dirname, pathname);
  serveFile(res, localPath);
});

server.on('error', (err) => {
  if (err.code === 'EADDRINUSE') {
    console.error(`\n  ⚠  Port ${PORT} is already in use.`);
    console.error(`     Kill the existing process:  fuser -k ${PORT}/tcp`);
    console.error(`     Or use a different port:    PORT=3001 node demo/server.js\n`);
  } else {
    console.error('Server error:', err);
  }
  process.exit(1);
});

server.listen(PORT, () => {
  console.log('');
  console.log('  ╔══════════════════════════════════════════════╗');
  console.log('  ║   📦  VibeGo Logistics — Demo Server        ║');
  console.log('  ╠══════════════════════════════════════════════╣');
  console.log(`  ║   Local:  http://localhost:${PORT}              ║`);
  console.log('  ║                                              ║');
  console.log('  ║   Make sure the backend is running on :8080  ║');
  console.log('  ╚══════════════════════════════════════════════╝');
  console.log('');
});