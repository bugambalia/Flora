import { defineConfig } from 'astro/config';

export default defineConfig({
  site: 'https://bugambalia.github.io',
  base: process.env.ASTRO_BASE || '/',
  output: 'static',
  build: {
    assets: '_astro',
  },
});
