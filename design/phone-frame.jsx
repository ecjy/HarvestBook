// PhoneFrame — 360x780 Android-style bezel with status bar + gesture pill.
// Content area is exactly 360 wide.

function PhoneFrame({ children, dark = false, bg, statusBarDark = false }) {
  const W = 360, H = 780;
  return (
    <div style={{
      width: W + 16, height: H + 16, padding: 8,
      borderRadius: 38, boxSizing: 'border-box',
      background: '#0E0B07',
      boxShadow: '0 18px 50px rgba(40, 28, 14, 0.18), 0 2px 6px rgba(40, 28, 14, 0.08), inset 0 0 0 1px rgba(255,255,255,0.04)',
    }}>
      <div style={{
        width: W, height: H,
        borderRadius: 30, overflow: 'hidden',
        background: bg || HB.bg,
        display: 'flex', flexDirection: 'column',
        position: 'relative',
        fontFamily: HB_FONTS.sans,
        color: HB.textPrimary,
      }}>
        <PhoneStatusBar dark={statusBarDark} />
        <div style={{ flex: 1, minHeight: 0, position: 'relative', display: 'flex', flexDirection: 'column' }}>
          {children}
        </div>
        <PhoneGestureBar dark={statusBarDark} />
      </div>
    </div>
  );
}

function PhoneStatusBar({ dark }) {
  const c = dark ? '#fff' : HB.textPrimary;
  return (
    <div style={{
      height: 28, flexShrink: 0,
      display: 'flex', alignItems: 'center',
      justifyContent: 'space-between',
      padding: '0 18px 0 20px',
      fontSize: 12, fontWeight: 600, color: c,
      ...tnum,
      position: 'relative',
    }}>
      <span>9:41</span>
      <div style={{
        position: 'absolute', left: '50%', top: 8,
        transform: 'translateX(-50%)',
        width: 10, height: 10, borderRadius: 5,
        background: '#0E0B07',
      }} />
      <div style={{ display: 'flex', alignItems: 'center', gap: 5 }}>
        {/* signal */}
        <svg width="14" height="10" viewBox="0 0 14 10" fill="none">
          <rect x="0" y="7" width="2" height="3" rx="0.5" fill={c}/>
          <rect x="4" y="5" width="2" height="5" rx="0.5" fill={c}/>
          <rect x="8" y="2.5" width="2" height="7.5" rx="0.5" fill={c}/>
          <rect x="12" y="0" width="2" height="10" rx="0.5" fill={c}/>
        </svg>
        {/* wifi */}
        <svg width="14" height="10" viewBox="0 0 14 10" fill="none">
          <path d="M7 9.5 L9.5 7 a3.5 3.5 0 0 0 -5 0 z" fill={c}/>
          <path d="M2 4 a7 7 0 0 1 10 0 l-1.4 1.4 a5 5 0 0 0 -7.2 0 z" fill={c} opacity="0.85"/>
        </svg>
        {/* battery */}
        <svg width="22" height="10" viewBox="0 0 22 10" fill="none">
          <rect x="0.5" y="0.5" width="18" height="9" rx="2" stroke={c} fill="none"/>
          <rect x="19.5" y="3" width="1.5" height="4" rx="0.5" fill={c}/>
          <rect x="2" y="2" width="13" height="6" rx="1" fill={c}/>
        </svg>
      </div>
    </div>
  );
}

function PhoneGestureBar({ dark }) {
  return (
    <div style={{
      height: 22, flexShrink: 0,
      display: 'flex', alignItems: 'center', justifyContent: 'center',
    }}>
      <div style={{
        width: 120, height: 4, borderRadius: 2,
        background: dark ? '#fff' : HB.textPrimary, opacity: 0.55,
      }} />
    </div>
  );
}

// ── Shared bottom nav ──
function BottomNav({ active = 'today', onChange }) {
  const tabs = [
    { id: 'today',    label: 'Today',    icon: IconBookOpen },
    { id: 'library',  label: 'Library',  icon: IconLibrary },
    { id: 'settings', label: 'Settings', icon: IconGear },
  ];
  return (
    <div style={{
      flexShrink: 0,
      background: HB.surface,
      borderTop: `1px solid ${HB.border}`,
      display: 'flex', alignItems: 'stretch',
      height: 64,
    }}>
      {tabs.map(t => {
        const isActive = active === t.id;
        const Icon = t.icon;
        return (
          <button key={t.id} onClick={() => onChange?.(t.id)} style={{
            flex: 1, border: 0, background: 'transparent',
            display: 'flex', flexDirection: 'column',
            alignItems: 'center', justifyContent: 'center', gap: 3,
            padding: '6px 0 8px',
            cursor: 'pointer',
            color: isActive ? HB.accent : HB.textSecondary,
            fontFamily: HB_FONTS.sans,
          }}>
            <div style={{
              padding: '2px 16px',
              borderRadius: 999,
              background: isActive ? HB.accentSofter : 'transparent',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              transition: 'background .15s',
            }}>
              <Icon size={22} filled={isActive} color={isActive ? HB.accent : HB.textSecondary} />
            </div>
            <span style={{
              fontSize: 11, fontWeight: isActive ? 600 : 500,
              letterSpacing: 0.2,
            }}>{t.label}</span>
          </button>
        );
      })}
    </div>
  );
}

// ── Icons (custom, hand-rolled — keep simple) ──
const IconBookOpen = ({ size = 22, color = 'currentColor', filled = false }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke={color} strokeWidth={filled ? 0 : 1.7} strokeLinecap="round" strokeLinejoin="round">
    {filled ? (
      <path d="M3 5 C 6 5, 9 5.5, 12 7 C 15 5.5, 18 5, 21 5 L21 18 C 18 18, 15 18.5, 12 20 C 9 18.5, 6 18, 3 18 Z" fill={color}/>
    ) : (
      <>
        <path d="M3 5.5 C 6 5.5, 9 6, 12 7.5 C 15 6, 18 5.5, 21 5.5 L21 18.2 C 18 18.2, 15 18.7, 12 20.2 C 9 18.7, 6 18.2, 3 18.2 Z"/>
        <path d="M12 7.5 V 20.2"/>
      </>
    )}
  </svg>
);

const IconLibrary = ({ size = 22, color = 'currentColor', filled = false }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill={filled ? color : 'none'} stroke={color} strokeWidth={filled ? 0 : 1.7} strokeLinecap="round" strokeLinejoin="round">
    <rect x="3" y="4" width="3.4" height="16" rx="0.6"/>
    <rect x="7.6" y="4" width="3.4" height="16" rx="0.6"/>
    <rect x="13.2" y="6" width="3.2" height="14" rx="0.6" transform="rotate(-12 14.8 13)"/>
  </svg>
);

const IconGear = ({ size = 22, color = 'currentColor', filled = false }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill={filled ? color : 'none'} stroke={color} strokeWidth={filled ? 0 : 1.7} strokeLinecap="round" strokeLinejoin="round">
    <circle cx="12" cy="12" r="3"/>
    <path d="M12 2 V 4 M12 20 V 22 M4.2 4.2 L 5.6 5.6 M18.4 18.4 L 19.8 19.8 M2 12 H 4 M20 12 H 22 M4.2 19.8 L 5.6 18.4 M18.4 5.6 L 19.8 4.2"/>
  </svg>
);

Object.assign(window, { PhoneFrame, BottomNav, IconBookOpen, IconLibrary, IconGear });
