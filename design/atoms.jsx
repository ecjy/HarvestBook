// Shared HarvestBook UI atoms: app chips, book covers, buttons, switches, icons.

// AppSquare — colored rounded tile representing a reading app. Uses initials,
// not brand logos.
function AppSquare({ app, size = 28, radius = 7 }) {
  const map = {
    kindle:    { bg: HB.appOrange, label: 'K', name: 'Kindle' },
    libby:     { bg: HB.appBlue,   label: 'L', name: 'Libby' },
    kobo:      { bg: HB.appGrey,   label: 'k', name: 'Kobo' },
    playbooks: { bg: HB.appGreen,  label: 'P', name: 'Play Books' },
    moon:      { bg: HB.appPurple, label: 'M', name: 'Moon+' },
  };
  const a = map[app] || map.kindle;
  return (
    <div style={{
      width: size, height: size, borderRadius: radius,
      background: a.bg, color: '#fff',
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      fontSize: Math.round(size * 0.5), fontWeight: 600,
      fontFamily: HB_FONTS.serif,
      flexShrink: 0,
      letterSpacing: -0.5,
      boxShadow: '0 1px 0 rgba(0,0,0,0.04) inset, 0 -2px 0 rgba(0,0,0,0.08) inset',
    }}>{a.label}</div>
  );
}

// AppChip — small inline chip with colored dot + app name + optional duration.
function AppChip({ app, children, size = 'sm' }) {
  const map = {
    kindle:    { c: HB.appOrange, name: 'Kindle' },
    libby:     { c: HB.appBlue,   name: 'Libby' },
    kobo:      { c: HB.appGrey,   name: 'Kobo' },
    playbooks: { c: HB.appGreen,  name: 'Play Books' },
    moon:      { c: HB.appPurple, name: 'Moon+' },
  };
  const a = map[app];
  const fs = size === 'lg' ? 13 : 12;
  return (
    <span style={{
      display: 'inline-flex', alignItems: 'center', gap: 6,
      fontSize: fs, color: HB.textSecondary, lineHeight: 1,
      fontWeight: 500,
    }}>
      <span style={{ width: 8, height: 8, borderRadius: 2, background: a.c, flexShrink: 0 }} />
      <span>{a.name}</span>
      {children && <>
        <span style={{ color: HB.textTertiary, margin: '0 1px' }}>·</span>
        <span style={tnum}>{children}</span>
      </>}
    </span>
  );
}

// Book cover — generic spine-like rectangle with a serif initial.
function BookCover({ title = 'Book', color = '#7B1E1E', size = 44 }) {
  const w = Math.round(size * 0.78);
  const h = size;
  const initial = (title[0] || '?').toUpperCase();
  return (
    <div style={{
      width: w, height: h, flexShrink: 0,
      background: color,
      borderRadius: 2,
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      color: 'rgba(255,255,255,0.92)',
      fontFamily: HB_FONTS.serif,
      fontSize: Math.round(h * 0.42),
      fontWeight: 600,
      boxShadow:
        `inset -2px 0 0 rgba(0,0,0,0.18), inset 2px 0 0 rgba(255,255,255,0.06), 0 1px 2px rgba(0,0,0,0.12)`,
      position: 'relative',
    }}>
      {/* subtle spine line */}
      <div style={{
        position: 'absolute', left: 4, top: 4, bottom: 4,
        width: 1, background: 'rgba(255,255,255,0.18)',
      }} />
      <span style={{ marginLeft: 4 }}>{initial}</span>
    </div>
  );
}

// Filled accent button
function FilledButton({ children, onClick, full = false, disabled = false, style = {} }) {
  return (
    <button onClick={onClick} disabled={disabled} style={{
      border: 0,
      background: disabled ? HB.surfaceVariant : HB.accent,
      color: disabled ? HB.textTertiary : '#FFFEF9',
      padding: '12px 22px',
      borderRadius: 999,
      fontWeight: 600, fontSize: 14,
      letterSpacing: 0.2,
      cursor: disabled ? 'default' : 'pointer',
      fontFamily: HB_FONTS.sans,
      width: full ? '100%' : 'auto',
      transition: 'transform .1s, background .15s',
      ...style,
    }}>{children}</button>
  );
}

// Text button
function TextButton({ children, onClick, danger = false, style = {} }) {
  return (
    <button onClick={onClick} style={{
      border: 0, background: 'transparent',
      color: danger ? HB.error : HB.accent,
      padding: '10px 14px',
      borderRadius: 999,
      fontWeight: 600, fontSize: 14,
      cursor: 'pointer',
      fontFamily: HB_FONTS.sans,
      ...style,
    }}>{children}</button>
  );
}

// Material 3 style switch
function Switch({ checked, onChange }) {
  const w = 44, h = 24, pad = 2;
  const thumb = checked ? 18 : 12;
  return (
    <button onClick={() => onChange?.(!checked)} style={{
      width: w, height: h, borderRadius: h / 2,
      border: checked ? `2px solid ${HB.accent}` : `2px solid ${HB.textTertiary}`,
      background: checked ? HB.accent : 'transparent',
      padding: 0, cursor: 'pointer',
      position: 'relative',
      flexShrink: 0,
      transition: 'background .18s, border-color .18s',
    }}>
      <div style={{
        position: 'absolute',
        top: '50%', left: checked ? w - thumb - pad - 2 : pad,
        transform: 'translateY(-50%)',
        width: thumb, height: thumb, borderRadius: '50%',
        background: checked ? '#FFFEF9' : HB.textTertiary,
        transition: 'left .18s, width .18s, height .18s, background .18s',
      }} />
    </button>
  );
}

// Radio dot (Material 3)
function Radio({ checked }) {
  return (
    <div style={{
      width: 20, height: 20, borderRadius: '50%',
      border: `2px solid ${checked ? HB.accent : HB.textTertiary}`,
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      flexShrink: 0, transition: 'border-color .15s',
    }}>
      {checked && <div style={{
        width: 10, height: 10, borderRadius: '50%', background: HB.accent,
      }} />}
    </div>
  );
}

// ── Small line icons ──
const SI = (path, props = {}) => ({ size = 20, color = 'currentColor', strokeWidth = 1.7 }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none"
       stroke={color} strokeWidth={strokeWidth}
       strokeLinecap="round" strokeLinejoin="round" {...props}>
    {path}
  </svg>
);

const IconSettings  = SI(<><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h0a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v0a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></>);
const IconPlus      = SI(<><path d="M12 5v14M5 12h14"/></>);
const IconBack      = SI(<><path d="M19 12H5M12 19l-7-7 7-7"/></>);
const IconChevR     = SI(<><path d="M9 6l6 6-6 6"/></>);
const IconChevD     = SI(<><path d="M6 9l6 6 6-6"/></>);
const IconSearch    = SI(<><circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/></>);
const IconAlert     = SI(<><path d="M10.3 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.7 3.86a2 2 0 0 0-3.4 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></>);
const IconCheck     = SI(<><polyline points="20 6 9 17 4 12"/></>);
const IconMore      = SI(<><circle cx="12" cy="5" r="1.4" fill="currentColor"/><circle cx="12" cy="12" r="1.4" fill="currentColor"/><circle cx="12" cy="19" r="1.4" fill="currentColor"/></>);
const IconDownload  = SI(<><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></>);
const IconTrash     = SI(<><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></>);
const IconExternal  = SI(<><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></>);
const IconClock     = SI(<><circle cx="12" cy="12" r="9"/><polyline points="12 7 12 12 15 14"/></>);

// SectionHeader — small caps tracked label
function SectionHeader({ children, style = {} }) {
  return <div style={{
    fontSize: 11, fontWeight: 700, letterSpacing: 1.4,
    color: HB.textSecondary, textTransform: 'uppercase',
    padding: '0 20px', marginBottom: 8,
    ...style,
  }}>{children}</div>;
}

Object.assign(window, {
  AppSquare, AppChip, BookCover, FilledButton, TextButton, Switch, Radio,
  SectionHeader,
  IconSettings, IconPlus, IconBack, IconChevR, IconChevD, IconSearch, IconAlert,
  IconCheck, IconMore, IconDownload, IconTrash, IconExternal, IconClock,
});
