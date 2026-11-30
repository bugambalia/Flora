# Flora — Landing Page (Astro)

Landing page oficial para **Flora — Reproductor Musical Botánico**, construida con **Astro** siguiendo el sistema visual de herbario ilustrado del proyecto (`Papel` y `Nocturno`).

## Comandos locales

```bash
cd landing
npm install
npm run dev      # Servidor de desarrollo en http://localhost:4321
npm run check    # Verificación de tipos con astro check
npm run build    # Compilación estática en landing/dist/
npm run preview  # Vista previa local de la build de producción
```

## Despliegue con subruta (GitHub Pages)

Si publicas la landing bajo una subruta como `/Flora/`, define `ASTRO_BASE`:

```bash
ASTRO_BASE=/Flora/ npm run build
```
