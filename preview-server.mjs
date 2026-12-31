import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';

const PORT = Number(process.env.PORT) || 3000;

function readAppVersion() {
  try {
    const raw = fs.readFileSync(path.join(process.cwd(), 'VERSION'), 'utf8');
    const lines = raw
      .split(/\r?\n/)
      .map((line) => line.trim())
      .filter(Boolean);
    if (lines.length >= 2) {
      return `${lines[0]} (compilación ${lines[1]})`;
    }
    if (lines.length === 1) {
      return lines[0];
    }
  } catch {
    // Fallback if VERSION file is unavailable
  }
  return '2.2.1';
}

const server = http.createServer((req, res) => {
  if (req.url === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
    res.end(JSON.stringify({ status: 'ok', platform: 'android' }));
    return;
  }

  const versionLabel = readAppVersion();
  const html = `<!doctype html>
<html lang="es">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>FabiToDo — Proyecto Android Nativo</title>
  <meta name="description" content="FabiToDo es una aplicación nativa para Android desarrollada en Kotlin y Jetpack Compose." />
  <style>
    :root {
      color-scheme: light dark;
      --bg: #f6f7f9;
      --card: #ffffff;
      --text: #111827;
      --muted: #4b5563;
      --border: #e5e7eb;
      --accent: #2563eb;
    }
    @media (prefers-color-scheme: dark) {
      :root {
        --bg: #0f1115;
        --card: #171a21;
        --text: #f3f4f6;
        --muted: #9ca3af;
        --border: #262b36;
        --accent: #60a5fa;
      }
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      min-height: 100vh;
      display: grid;
      place-items: center;
      padding: 24px;
      font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif;
      background: var(--bg);
      color: var(--text);
    }
    main {
      width: 100%;
      max-width: 520px;
      background: var(--card);
      border: 1px solid var(--border);
      border-radius: 16px;
      padding: 28px;
      line-height: 1.55;
    }
    h1 {
      margin: 0 0 8px;
      font-size: 1.35rem;
      font-weight: 700;
    }
    .version {
      margin: 0 0 16px;
      font-size: 0.9rem;
      color: var(--muted);
    }
    p {
      margin: 0 0 14px;
      font-size: 0.96rem;
      color: var(--muted);
    }
    a {
      color: var(--accent);
      text-decoration: none;
      font-weight: 600;
    }
    a:hover {
      text-decoration: underline;
    }
  </style>
</head>
<body>
  <main>
    <h1>FabiToDo (Android Nativo)</h1>
    <p class="version">Versión actual: ${versionLabel}</p>
    <p>Este proyecto corresponde a una aplicación nativa de Android desarrollada en Kotlin y Jetpack Compose. No cuenta con una versión web ejecutable en el navegador; su compilación y prueba se realizan mediante Android Studio o Gradle.</p>
    <p>Repositorio oficial: <a href="https://github.com/Fabi-Apps/FabiToDo" target="_blank" rel="noopener noreferrer">github.com/Fabi-Apps/FabiToDo</a></p>
  </main>
</body>
</html>`;

  res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
  res.end(html);
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`FabiToDo preview service listening on port ${PORT}`);
});
