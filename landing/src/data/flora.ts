export interface FloraFeature {
  id: string;
  numeral: string;
  kicker: string;
  title: string;
  description: string;
  highlights: string[];
  icon: 'audio' | 'spectrum' | 'equalizer' | 'palette' | 'library' | 'herbarium';
}

export interface BotanicalSpeciesCard {
  id: string;
  commonName: string;
  scientificName: string;
  family: string;
  region: string;
  coordinates: string;
  soilPh: string;
  humidity: string;
  genres: string[];
  unlockHint: string;
  description: string;
  audioNote: string;
  accentHex: string;
  image: string;
}

export interface PlayerThemeCard {
  id: string;
  name: string;
  subtitle: string;
  image: string;
  forestHex: string;
  glowHex: string;
  accentHex: string;
}

export interface EqPreset {
  id: string;
  label: string;
  subtitle: string;
  bands: number[]; // values in -1000..1000 mB
  bassBoost: number; // 0..1000
  virtualizer: number; // 0..1000
}

export interface ScreenshotItem {
  id: string;
  title: string;
  screenName: string;
  caption: string;
  image: string;
}

export const FLORA_META = {
  appName: 'Flora',
  tagline: 'Herbario Musical para Android',
  version: 'v1.0',
  versionDate: '2026-11-25',
  packageId: 'com.aistudio.herbariumplayer.bvnqtx',
  minAndroid: 'Android 7.0+ (API 24)',
  targetSdk: 'targetSdk 36',
  repoUrl: 'https://github.com/bugambalia/Flora',
  releasesUrl: 'https://github.com/bugambalia/Flora/releases',
  latestReleaseUrl: 'https://github.com/bugambalia/Flora/releases/latest',
  changelogUrl: 'https://github.com/bugambalia/Flora/blob/main/CHANGELOG.md',
  pagesUrl: 'https://bugambalia.github.io/Flora/',
  shaCommand: 'sha256sum -c Flora-v1.0.apk.sha256',
};

export const HERO_METRICS = [
  { label: 'Operación', value: '100 % local y sin conexión' },
  { label: 'Motor de audio', value: 'Media3 · ExoPlayer' },
  { label: 'Ecualización', value: '5 bandas + Bass Boost' },
  { label: 'Colección', value: '8 láminas y 12 temas' },
];

export const FLORA_FEATURES: FloraFeature[] = [
  {
    id: 'playback',
    numeral: '01',
    kicker: 'MOTOR MEDIA3 / EXOPLAYER',
    title: 'Reproducción continua, Gapless y Crossfade',
    description:
      'Servicio multimedia en primer plano con comandos de sesión dedicados, transición sin silencios entre pistas y fundido cruzado progresivo.',
    highlights: [
      'Cola flexible con «Reproducir siguiente» y reordenamiento',
      'Velocidad de reproducción ajustable y temporizador de reposo',
      'Controles sincronizados en pantalla de bloqueo y notificación',
    ],
    icon: 'audio',
  },
  {
    id: 'visualizer',
    numeral: '02',
    kicker: 'ANÁLISIS ESPECTRAL FFT',
    title: 'Visualizador orgánico que florece al ritmo',
    description:
      'Descompone graves, medios y agudos en tiempo real sobre PCM para animar hojas, pétalos y anillos botánicos en «Ahora suena».',
    highlights: [
      'Tablas FFT precalculadas para 60 fps fluidos',
      'Lectura diferida en fase de dibujo para cero tirones',
      'Disolución floral sincronizada durante el crossfade',
    ],
    icon: 'spectrum',
  },
  {
    id: 'equalizer',
    numeral: '03',
    kicker: 'ECUALIZADOR BOTÁNICO',
    title: 'Cinco tallos vivos para esculpir tu sonido',
    description:
      'Cada banda de frecuencia cobra vida como una especie distinta: su altura e inclinación responden al nivel acústico de tu curva.',
    highlights: [
      '9 perfiles curados: Voz, Bajos, Dosel Monstera, Oro de Ginkgo y más',
      'Bass Boost y Virtualizer envolvente nativos',
      'Curvas guardadas automáticamente en DataStore',
    ],
    icon: 'equalizer',
  },
  {
    id: 'chameleon',
    numeral: '04',
    kicker: 'MODO CAMALEÓN Y LETRAS',
    title: 'Paletas reactivas y letras sincronizadas .lrc',
    description:
      'Extrae los pigmentos dominantes de cada carátula con AndroidX Palette o elige entre 12 láminas botánicas ilustradas para el reproductor.',
    highlights: [
      'Temas Claro (Papel), Oscuro (Nocturno) y Sistema',
      'Editor e importador directo de archivos .lrc sincronizados',
      'Portadas personalizadas con Android Photo Picker sin permisos invasivos',
    ],
    icon: 'palette',
  },
  {
    id: 'library',
    numeral: '05',
    kicker: 'FONOTECA INTELIGENTE',
    title: 'Escaneo SAF automático e índice táctil A–Z',
    description:
      'Detecta automáticamente carpetas de música con umbral de duración configurable (90 s por defecto) y organiza tu catálogo sin duplicados.',
    highlights: [
      'Orden por título, artista, álbum, duración o más escuchadas',
      'Filtros instantáneos por carpeta fuente (FUENTES) y género',
      'Índice vertical alfabético para saltar al instante entre miles de temas',
    ],
    icon: 'library',
  },
  {
    id: 'herbarium',
    numeral: '06',
    kicker: 'HERBARIO Y LISTAS',
    title: 'Especies desbloqueables y playlists M3U / JSON',
    description:
      'Escuchar géneros diversos, marcar favoritas o curar listas desbloquea fichas anatómicas ilustradas con notas botánicas y métricas.',
    highlights: [
      'Exporta, importa, duplica y reordena playlists en M3U o JSON',
      'Fichas con anatomía floral, pH del suelo, coordenadas y reseña sonora',
      'Base de datos local Room con respaldo selectivo sin nube',
    ],
    icon: 'herbarium',
  },
];

export const BOTANICAL_SPECIES: BotanicalSpeciesCard[] = [
  {
    id: 'tiger_lily',
    commonName: 'Lirio Tigre',
    scientificName: 'Lilium lancifolium',
    family: 'Liliaceae',
    region: 'China, Japón y Corea',
    coordinates: '36.2048° N, 138.25° E',
    soilPh: 'pH 5.5',
    humidity: 'HR 60%',
    genres: ['Folk', 'Acústico', 'Clásico'],
    unlockHint: 'Espécimen inicial del herbario',
    description:
      'Lirio asiático de tépalos recurvados naranja ocre moteados con máculas púrpuras y bulbillos axilares oscuros.',
    audioNote: 'Sus armónicos cálidos evocan cuerdas acústicas y timbres de madera natural.',
    accentHex: '#B8442C',
    image: '/images/themes/flora_spider_lily.jpg',
  },
  {
    id: 'monstera',
    commonName: 'Costilla de Adán',
    scientificName: 'Monstera deliciosa',
    family: 'Araceae',
    region: 'Selvas húmedas de Mesoamérica',
    coordinates: '17.5046° N, 92.0436° O',
    soilPh: 'pH 6.0',
    humidity: 'HR 82%',
    genres: ['Ambient', 'Electrónica', 'Lo-Fi'],
    unlockHint: 'Reproduce música Ambient, Electrónica o Lo-Fi',
    description:
      'Trepadora hemiepífita de hojas coriáceas perforadas por fenestraciones naturales que filtran la luz del sotobosque.',
    audioNote: 'Las fenestraciones foliares reflejan la espacialidad de paisajes sonoros ambientales.',
    accentHex: '#204235',
    image: '/images/themes/flora_canopy_forest.jpg',
  },
  {
    id: 'ginkgo',
    commonName: 'Ginkgo Biloba',
    scientificName: 'Ginkgo biloba',
    family: 'Ginkgoaceae',
    region: 'Montes Tianmu, este de China',
    coordinates: '30.3350° N, 119.4400° E',
    soilPh: 'pH 6.4',
    humidity: 'HR 55%',
    genres: ['Jazz', 'Instrumental', 'Clásico'],
    unlockHint: 'Activa reproducción sin pausas (Gapless) o escucha Jazz',
    description:
      'Fósil viviente con más de 270 millones de años. Sus hojas en abanico exhiben venación dicotómica que vira al oro.',
    audioNote: 'Su simetría bifurcada simboliza la continuidad sin cortes del modo gapless.',
    accentHex: '#D5A342',
    image: '/images/themes/flora_blue_anemones.jpg',
  },
  {
    id: 'lavender',
    commonName: 'Orquídea de Niebla',
    scientificName: 'Cattleya azul mosaico',
    family: 'Orchidaceae',
    region: 'Cordillera y bosque andino',
    coordinates: '4.6382° N, 75.5701° O',
    soilPh: 'pH 6.2',
    humidity: 'HR 74%',
    genres: ['Chill', 'Meditación', 'Sueño'],
    unlockHint: 'Activa el temporizador de reposo o reproduce música Chill',
    description:
      'Epífita de pétalos azul cobalto reticulados con labelo dorado que florece entre la bruma andina.',
    audioNote: 'Acompaña sesiones nocturnas de baja fatiga auditiva y temporizador de sueño.',
    accentHex: '#23479C',
    image: '/images/themes/flora_cattleya_mosaic.jpg',
  },
  {
    id: 'lotus',
    commonName: 'Loto de Ciénaga',
    scientificName: 'Nelumbo nucifera',
    family: 'Nelumbonaceae',
    region: 'Ciénagas doradas y valles fluviales',
    coordinates: '9.2412° N, 74.7561° O',
    soilPh: 'pH 6.8',
    humidity: 'HR 88%',
    genres: ['Bossa', 'Soul', 'World'],
    unlockHint: 'Selecciona un perfil acústico o reproduce Bossa / Soul',
    description:
      'Planta acuática de hojas peltadas superhidrofóbicas que abren sus pétalos marfil sobre espejos de agua dorados.',
    audioNote: 'Su pureza hidrofóbica inspira la claridad espectral sin distorsión.',
    accentHex: '#C96B7D',
    image: '/images/themes/flora_lotus_pond.jpg',
  },
  {
    id: 'fern',
    commonName: 'Palma y Helecho Endémico',
    scientificName: 'Ceroxylon quindiuense',
    family: 'Dryopteridaceae',
    region: 'Valle de Cocora, Colombia',
    coordinates: '4.6375° N, 75.4892° O',
    soilPh: 'pH 5.2',
    humidity: 'HR 78%',
    genres: ['Indie', 'Rock', 'Bosque'],
    unlockHint: 'Crea tu primera lista personalizada o escucha Indie / Rock',
    description:
      'Flora ancestral de montaña que despliega frondas pinnadas entre la neblina y resguarda las laderas húmedas.',
    audioNote: 'Su espiral de Fibonacci refrenda el orden y la curaduría de tus listas.',
    accentHex: '#3E6B48',
    image: '/images/themes/flora_endemic_colombia.jpg',
  },
  {
    id: 'passiflora',
    commonName: 'Heliconia y Pasiflora',
    scientificName: 'Heliconia rostrata',
    family: 'Heliconiaceae',
    region: 'Selva húmeda tropical de América',
    coordinates: '5.0689° N, 75.5174° O',
    soilPh: 'pH 6.3',
    humidity: 'HR 76%',
    genres: ['Latina', 'Pop', 'Ritmo'],
    unlockHint: 'Ajusta el ecualizador o reproduce música Latina / Pop',
    description:
      'Inflorescencia colgante de brácteas escarlata con ribetes dorados que atraen colibríes en la espesura tropical.',
    audioNote: 'Sus filamentos y brácteas rítmicas recuerdan un analizador espectral vivo.',
    accentHex: '#B8442C',
    image: '/images/themes/flora_botanical_atlas.jpg',
  },
  {
    id: 'camellia',
    commonName: 'Amapola Dorada',
    scientificName: 'Papaver rhoeas (Var. cobalt)',
    family: 'Papaveraceae',
    region: 'Jardines de altura y herbarios',
    coordinates: '33.5902° N, 130.4017° E',
    soilPh: 'pH 5.6',
    humidity: 'HR 65%',
    genres: ['Nocturno', 'Piano', 'Favoritos'],
    unlockHint: 'Marca 2 pistas como favoritas o escucha Piano / Nocturno',
    description:
      'Floración bermellón con estambres dorados y follaje azul cobalto sobre pan de oro en el herbario nocturno.',
    audioNote: 'Asociada a la intimidad armónica del piano solista y colecciones favoritas.',
    accentHex: '#23479C',
    image: '/images/themes/flora_poppies_cobalt.jpg',
  },
];

export const PLAYER_THEMES: PlayerThemeCard[] = [
  {
    id: 'orchids_watercolor',
    name: 'Orquídeas Acuarela',
    subtitle: 'Bosque profundo y oro suave',
    image: '/images/themes/flora_orchids_watercolor.jpg',
    forestHex: '#204235',
    glowHex: '#B8442C',
    accentHex: '#E6C678',
  },
  {
    id: 'poppies_cobalt',
    name: 'Amapolas y Cobalto',
    subtitle: 'Azul real y pan de oro',
    image: '/images/themes/flora_poppies_cobalt.jpg',
    forestHex: '#18294A',
    glowHex: '#B8442C',
    accentHex: '#E6C678',
  },
  {
    id: 'chrysanthemum_moon',
    name: 'Luna y Crisantemo',
    subtitle: 'Tinta nocturna y bermellón',
    image: '/images/themes/flora_chrysanthemum_moon.jpg',
    forestHex: '#143844',
    glowHex: '#C94132',
    accentHex: '#F0DFB8',
  },
  {
    id: 'canopy_forest',
    name: 'Dosel del Bosque',
    subtitle: 'Verde umbrío de montaña',
    image: '/images/themes/flora_canopy_forest.jpg',
    forestHex: '#1D3C30',
    glowHex: '#5D8A4E',
    accentHex: '#DCE6B8',
  },
  {
    id: 'cattleya_mosaic',
    name: 'Cattleya Azul Mosaico',
    subtitle: 'Bosque andino y terracota',
    image: '/images/themes/flora_cattleya_mosaic.jpg',
    forestHex: '#233528',
    glowHex: '#B8442C',
    accentHex: '#E6C678',
  },
  {
    id: 'lotus_pond',
    name: 'Ciénaga Dorada',
    subtitle: 'Loto fluvial y ocre cálido',
    image: '/images/themes/flora_lotus_pond.jpg',
    forestHex: '#193840',
    glowHex: '#C9786B',
    accentHex: '#E6C678',
  },
  {
    id: 'spider_lily',
    name: 'Lirio Araña',
    subtitle: 'Cobalto sereno y carmesí',
    image: '/images/themes/flora_spider_lily.jpg',
    forestHex: '#143C4A',
    glowHex: '#C93A2F',
    accentHex: '#F3E7C9',
  },
  {
    id: 'blue_anemones',
    name: 'Anémonas Doradas',
    subtitle: 'Índigo botánico y ocre',
    image: '/images/themes/flora_blue_anemones.jpg',
    forestHex: '#1B2C4A',
    glowHex: '#D5A342',
    accentHex: '#F2D68A',
  },
  {
    id: 'endemic_colombia',
    name: 'Flora Endémica',
    subtitle: 'Páramo, palma de cera y niebla',
    image: '/images/themes/flora_endemic_colombia.jpg',
    forestHex: '#203A2E',
    glowHex: '#839C74',
    accentHex: '#E6C678',
  },
  {
    id: 'protea_rainforest',
    name: 'Selva Húmeda',
    subtitle: 'Salvia silvestre y coral',
    image: '/images/themes/flora_protea_rainforest.jpg',
    forestHex: '#23382B',
    glowHex: '#C95A3A',
    accentHex: '#E6C678',
  },
  {
    id: 'botanical_atlas',
    name: 'Atlas Ilustrado',
    subtitle: 'Lámina mixta de colección',
    image: '/images/themes/flora_botanical_atlas.jpg',
    forestHex: '#212D38',
    glowHex: '#B8442C',
    accentHex: '#E6C678',
  },
  {
    id: 'vintage_orchids',
    name: 'Orquídeas Clásicas',
    subtitle: 'Grabado naturalista nocturno',
    image: '/images/themes/flora_orchids_vintage.jpg',
    forestHex: '#1E362C',
    glowHex: '#A94D6A',
    accentHex: '#E6C678',
  },
];

export const EQ_FREQUENCIES = ['60 Hz', '230 Hz', '910 Hz', '3.6 kHz', '14 kHz'];
export const EQ_STEM_SPECIES = ['Monstera', 'Lirio', 'Ginkgo', 'Helecho', 'Orquídea'];

export const EQ_PRESETS: EqPreset[] = [
  {
    id: 'custom',
    label: 'Personalizado',
    subtitle: 'Curva acústica libre',
    bands: [220, -80, 120, -140, 380],
    bassBoost: 260,
    virtualizer: 220,
  },
  {
    id: 'botanical_natural',
    label: 'Voz',
    subtitle: 'Calidez orgánica y claridad vocal',
    bands: [-80, 140, 320, 220, 110],
    bassBoost: 160,
    virtualizer: 200,
  },
  {
    id: 'deep_roots',
    label: 'Bajos',
    subtitle: 'Raíces profundas y cuerpo terroso',
    bands: [480, 310, 80, -40, 90],
    bassBoost: 720,
    virtualizer: 280,
  },
  {
    id: 'forest_clarity',
    label: 'Agudos',
    subtitle: 'Brillo aéreo y detalle en cuerdas',
    bands: [-90, 20, 150, 310, 440],
    bassBoost: 120,
    virtualizer: 360,
  },
  {
    id: 'monstera_canopy',
    label: 'Dosel Monstera',
    subtitle: 'Espacialidad húmeda de selva',
    bands: [300, 160, -40, 140, 280],
    bassBoost: 460,
    virtualizer: 520,
  },
  {
    id: 'warm_acoustic',
    label: 'Oro de Ginkgo',
    subtitle: 'Medios sedosos para jazz e instrumental',
    bands: [100, 160, 180, 200, 140],
    bassBoost: 220,
    virtualizer: 240,
  },
  {
    id: 'lavender_nocturne',
    label: 'Niebla Andina',
    subtitle: 'Agudos suaves sin fatiga auditiva',
    bands: [180, 110, 40, -140, -260],
    bassBoost: 200,
    virtualizer: 320,
  },
];

export const SCREENSHOTS: ScreenshotItem[] = [
  {
    id: 'floracion',
    title: 'Floración (Inicio)',
    screenName: 'Lámina del día',
    caption: 'Pantalla principal con la especie destacada, ecosistemas musicales y acceso al herbario.',
    image: '/images/screenshots/screenshot_1_c58c7ab5.png',
  },
  {
    id: 'canciones',
    title: 'Canciones e índice A–Z',
    screenName: 'Catálogo completo',
    caption: 'Búsqueda instantánea, filtros por carpeta fuente y barra vertical alfabética táctil.',
    image: '/images/screenshots/screenshot_2_ffc40865.png',
  },
  {
    id: 'playlists',
    title: 'Playlists botánicas',
    screenName: 'Colecciones M3U / JSON',
    caption: 'Organiza listas curadas, duplica colecciones e importa o exporta en formatos abiertos.',
    image: '/images/screenshots/screenshot_3_f209375b.png',
  },
  {
    id: 'playlist-detail',
    title: 'Detalle de Playlist',
    screenName: 'Ciénaga dorada',
    caption: 'Cabecera ilustrada con duración total, reordenamiento y reproducción continua.',
    image: '/images/screenshots/screenshot_4_5d8ab5d1.png',
  },
  {
    id: 'mini-player',
    title: 'Mini-reproductor y desbloqueo',
    screenName: 'Especie florecida',
    caption: 'Barra flotante siempre accesible y avisos vivos cuando desbloqueas una nueva lámina.',
    image: '/images/screenshots/screenshot_5_5ccba310.png',
  },
  {
    id: 'equalizer',
    title: 'Ecualizador de tallos',
    screenName: 'Curva acústica',
    caption: 'Ecualizador de 5 bandas representado como tallos animados, Bass Boost y Virtualizer.',
    image: '/images/screenshots/screenshot_6_151e2da8.png',
  },
];

export const RELEASE_ASSETS = [
  {
    name: 'Flora-v1.0.apk',
    kind: 'APK firmado',
    note: 'Instalación directa para Android 7.0 o superior (minificado con R8)',
    href: 'https://github.com/bugambalia/Flora/releases',
  },
  {
    name: 'Flora-v1.0.aab',
    kind: 'Android App Bundle',
    note: 'Paquete optimizado para distribución modular',
    href: 'https://github.com/bugambalia/Flora/releases',
  },
  {
    name: 'Flora-v1.0.apk.sha256',
    kind: 'Verificación SHA-256',
    note: 'Suma criptográfica para validar la integridad del paquete',
    href: 'https://github.com/bugambalia/Flora/releases',
  },
];
