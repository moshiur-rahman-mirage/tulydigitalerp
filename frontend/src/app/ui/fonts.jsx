// Fonts are self-hosted (latin subset, from Google Fonts, SIL OFL) so `next build`
// never needs network access. next/font/google fetches at build time, and a stalled
// fetch can hang the Docker build.
import localFont from 'next/font/local';

export const ibmPlexSans = localFont({
  src: [
    { path: './font-files/ibm-plex-sans-400.woff2', weight: '400', style: 'normal' },
    { path: './font-files/ibm-plex-sans-500.woff2', weight: '500', style: 'normal' },
    { path: './font-files/ibm-plex-sans-600.woff2', weight: '600', style: 'normal' },
    { path: './font-files/ibm-plex-sans-700.woff2', weight: '700', style: 'normal' },
  ],
  variable: '--font-erp-ui',
  display: 'swap',
  fallback: ['system-ui', 'Segoe UI', 'Arial', 'sans-serif'],
});

export const ibmPlexMono = localFont({
  src: [
    { path: './font-files/ibm-plex-mono-400.woff2', weight: '400', style: 'normal' },
    { path: './font-files/ibm-plex-mono-500.woff2', weight: '500', style: 'normal' },
    { path: './font-files/ibm-plex-mono-600.woff2', weight: '600', style: 'normal' },
  ],
  variable: '--font-erp-num',
  display: 'swap',
  fallback: ['ui-monospace', 'Consolas', 'monospace'],
});
