// HarvestBook design tokens — "Warm paper"
const HB = {
  bg: '#F5F0E6',
  surface: '#FFFEF9',
  surfaceVariant: '#EBE3D2',
  border: '#EBE3D2',
  textPrimary: '#2C2418',
  textSecondary: '#6B5D45',
  textTertiary: '#9A8B6F',
  accent: '#8B5A2B',
  accentSoft: '#D4B896',
  accentSofter: '#E8D9BE',
  success: '#4A7C59',
  warning: '#B8860B',
  warningSoft: '#EEDFB3',
  error: '#A0432B',
  // App identity colors (abstract reading-app palette — not brand logos)
  appOrange: '#D97757', // Kindle slot
  appBlue: '#3B82C4',   // Libby slot
  appGrey: '#9C9085',   // Kobo slot
  appGreen: '#5A8C5A',  // Play Books slot
  appPurple: '#8568A8', // Moon+ slot
  scrim: 'rgba(28, 24, 20, 0.55)',
};

const HB_FONTS = {
  serif: '"Lora", "Source Serif Pro", Georgia, serif',
  sans: '"Inter", "Roboto", system-ui, -apple-system, sans-serif',
  mono: '"JetBrains Mono", "SF Mono", ui-monospace, monospace',
};

// shared style helpers
const hbCard = {
  background: HB.surface,
  border: `1px solid ${HB.border}`,
  borderRadius: 12,
  boxSizing: 'border-box',
};

const tnum = { fontVariantNumeric: 'tabular-nums' };

window.HB = HB;
window.HB_FONTS = HB_FONTS;
window.hbCard = hbCard;
window.tnum = tnum;
