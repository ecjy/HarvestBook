// Settings + Onboarding screens.

function SettingsAppBar() {
  return (
    <div style={{
      flexShrink: 0, height: 56,
      display: 'flex', alignItems: 'center',
      padding: '0 4px 0 8px', background: HB.bg,
    }}>
      <button style={{
        width: 44, height: 44, border: 0, background: 'transparent',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        cursor: 'pointer', color: HB.textPrimary, borderRadius: 22,
      }}>
        <IconBack size={22} color={HB.textPrimary} strokeWidth={1.8}/>
      </button>
      <div style={{
        flex: 1, fontSize: 18, fontWeight: 600,
        color: HB.textPrimary, letterSpacing: -0.1,
      }}>Settings</div>
    </div>
  );
}

// SettingsRow — used inside a grouped card-list section.
// Rendered as a div (not button) because the trailing slot can itself be a
// button (Switch); buttons can't nest.
function SettingsRow({ leading, headline, supporting, trailing, last, danger, onClick }) {
  return (
    <div onClick={onClick} role={onClick ? 'button' : undefined} style={{
      width: '100%', cursor: onClick ? 'pointer' : 'default',
      padding: '12px 16px',
      display: 'flex', alignItems: 'center', gap: 14,
      borderBottom: last ? 'none' : `1px solid ${HB.surfaceVariant}`,
      textAlign: 'left',
      fontFamily: HB_FONTS.sans,
      color: danger ? HB.error : HB.textPrimary,
    }}>
      {leading && <div style={{ flexShrink: 0 }}>{leading}</div>}
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontSize: 14, fontWeight: 500, lineHeight: 1.3 }}>{headline}</div>
        {supporting && <div style={{
          fontSize: 12, color: HB.textTertiary, marginTop: 2,
        }}>{supporting}</div>}
      </div>
      {trailing && <div style={{ flexShrink: 0, display: 'flex', alignItems: 'center' }}>{trailing}</div>}
    </div>
  );
}

function GroupCard({ children, style = {} }) {
  return (
    <div style={{
      margin: '0 20px 6px',
      ...hbCard,
      overflow: 'hidden',
      ...style,
    }}>{children}</div>
  );
}

function SettingsScreen() {
  const [tab, setTab] = React.useState('settings');
  const [apps, setApps] = React.useState({
    kindle: true, libby: true, kobo: false, playbooks: false, moon: false,
  });
  return (
    <PhoneFrame>
      <SettingsAppBar />
      <div style={{ flex: 1, overflowY: 'auto', padding: '8px 0 20px' }}>

        <SectionHeader>Tracked apps</SectionHeader>
        <GroupCard>
          <SettingsRow
            leading={<AppSquare app="kindle" />}
            headline="Kindle"
            supporting="installed"
            trailing={<Switch checked={apps.kindle} onChange={v => setApps(a => ({...a, kindle: v}))}/>}
          />
          <SettingsRow
            leading={<AppSquare app="libby" />}
            headline="Libby"
            supporting="installed"
            trailing={<Switch checked={apps.libby} onChange={v => setApps(a => ({...a, libby: v}))}/>}
          />
          <SettingsRow
            leading={<AppSquare app="kobo" />}
            headline="Kobo"
            supporting="not installed"
            trailing={<Switch checked={apps.kobo} onChange={v => setApps(a => ({...a, kobo: v}))}/>}
            last
          />
        </GroupCard>
        <button style={{
          border: 0, background: 'transparent',
          color: HB.accent, fontWeight: 600, fontSize: 13,
          padding: '8px 20px 14px', cursor: 'pointer',
          fontFamily: HB_FONTS.sans,
          display: 'flex', alignItems: 'center', gap: 6,
        }}>
          <IconPlus size={14} color={HB.accent} strokeWidth={2.2}/> Add app
        </button>

        <SectionHeader>Permissions</SectionHeader>
        <GroupCard>
          <SettingsRow
            headline="Usage access"
            supporting="Required for session tracking"
            trailing={
              <span style={{
                display: 'flex', alignItems: 'center', gap: 5,
                color: HB.success, fontSize: 13, fontWeight: 600,
              }}>
                <IconCheck size={14} color={HB.success} strokeWidth={2.6}/> Granted
              </span>
            }
          />
          <SettingsRow
            headline="Notifications"
            supporting="Confirm-the-book pings"
            trailing={
              <span style={{
                display: 'flex', alignItems: 'center', gap: 5,
                color: HB.success, fontSize: 13, fontWeight: 600,
              }}>
                <IconCheck size={14} color={HB.success} strokeWidth={2.6}/> Granted
              </span>
            }
            last
          />
        </GroupCard>
        <div style={{ height: 16 }} />

        <SectionHeader>Data</SectionHeader>
        <GroupCard>
          <SettingsRow
            leading={<IconDownload size={20} color={HB.textSecondary}/>}
            headline="Export reading history"
            supporting="CSV · all sessions and books"
            trailing={<IconChevR size={18} color={HB.textTertiary}/>}
            onClick={() => {}}
          />
          <SettingsRow
            leading={<IconTrash size={20} color={HB.error}/>}
            headline="Delete all data"
            supporting="Cannot be undone"
            trailing={<IconChevR size={18} color={HB.error}/>}
            danger last
            onClick={() => {}}
          />
        </GroupCard>
        <div style={{ height: 18 }} />

        <SectionHeader>About</SectionHeader>
        <div style={{ padding: '0 20px' }}>
          <div style={{ fontSize: 14, color: HB.textPrimary, fontWeight: 500 }}>
            HarvestBook <span style={{ color: HB.textSecondary, fontWeight: 400, ...tnum }}>v1.0</span>
          </div>
          <a href="#" style={{
            fontSize: 13, color: HB.accent, marginTop: 4,
            display: 'inline-flex', alignItems: 'center', gap: 4,
            textDecoration: 'none', fontWeight: 500,
          }}>
            github.com/ecjy/HarvestBook <IconExternal size={12} color={HB.accent} strokeWidth={2}/>
          </a>
        </div>
      </div>
      <BottomNav active={tab} onChange={setTab} />
    </PhoneFrame>
  );
}

// ── Onboarding step 3 — pick apps ──

function ProgressDots({ active = 3, total = 3 }) {
  return (
    <div style={{ display: 'flex', gap: 6 }}>
      {Array.from({ length: total }).map((_, i) => {
        const on = i < active;
        return (
          <div key={i} style={{
            width: on ? 22 : 8, height: 8, borderRadius: 4,
            background: on ? HB.accent : HB.surfaceVariant,
            transition: 'width .25s, background .2s',
          }} />
        );
      })}
    </div>
  );
}

function OnboardingScreen() {
  const [apps, setApps] = React.useState({
    kindle: true, libby: true, kobo: false, playbooks: false, moon: false,
  });
  const row = (id, name, installed) => (
    <div style={{
      padding: '12px 16px',
      display: 'flex', alignItems: 'center', gap: 14,
      borderBottom: `1px solid ${HB.surfaceVariant}`,
    }}>
      <AppSquare app={id} />
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontSize: 14, fontWeight: 500, color: HB.textPrimary }}>{name}</div>
        <div style={{
          fontSize: 12, color: installed ? HB.textTertiary : HB.textTertiary,
          marginTop: 2,
        }}>{installed ? 'installed' : 'not installed'}</div>
      </div>
      <Switch checked={apps[id]} onChange={v => setApps(a => ({...a, [id]: v}))} />
    </div>
  );
  return (
    <PhoneFrame>
      <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflowY: 'auto' }}>
        {/* progress + skip area */}
        <div style={{
          padding: '20px 20px 12px',
          display: 'flex', alignItems: 'center', justifyContent: 'space-between',
        }}>
          <ProgressDots active={3} total={3}/>
          <span style={{ fontSize: 12, color: HB.textTertiary, ...tnum }}>Step 3 of 3</span>
        </div>

        <div style={{ padding: '12px 20px 20px' }}>
          <div style={{
            fontFamily: HB_FONTS.serif,
            fontSize: 26, fontWeight: 600,
            color: HB.textPrimary, letterSpacing: -0.4,
            lineHeight: 1.15,
            textWrap: 'balance',
          }}>Which apps do you read in?</div>
          <div style={{
            fontSize: 14, color: HB.textSecondary,
            marginTop: 10, lineHeight: 1.45, textWrap: 'pretty',
          }}>
            Toggle on the apps you use to read. You can change this later.
          </div>
        </div>

        <div style={{ margin: '0 20px 14px', ...hbCard, overflow: 'hidden' }}>
          {row('kindle', 'Kindle', true)}
          {row('libby', 'Libby', true)}
          {row('kobo', 'Kobo', false)}
          {row('playbooks', 'Google Play Books', true)}
          <div style={{ borderBottom: 'none' }}>
            {row('moon', 'Moon+ Reader', true)}
          </div>
        </div>
        <button style={{
          margin: '0 20px',
          border: 0, background: 'transparent',
          color: HB.accent, fontWeight: 600, fontSize: 13,
          padding: '4px 0 16px', cursor: 'pointer',
          fontFamily: HB_FONTS.sans, textAlign: 'left',
          display: 'flex', alignItems: 'center', gap: 6,
        }}>
          <IconPlus size={14} color={HB.accent} strokeWidth={2.2}/> Add another app
        </button>

        <div style={{ flex: 1 }} />
        <div style={{ padding: '12px 20px 24px' }}>
          <FilledButton full>
            Done →
          </FilledButton>
        </div>
      </div>
    </PhoneFrame>
  );
}

Object.assign(window, { SettingsScreen, OnboardingScreen });
