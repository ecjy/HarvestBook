// Today screens — default & empty.

function TodayAppBar({ onSettings }) {
  return (
    <div style={{
      flexShrink: 0,
      height: 56,
      display: 'flex', alignItems: 'center',
      padding: '0 8px 0 20px',
      background: HB.bg,
    }}>
      <div style={{
        flex: 1,
        fontFamily: HB_FONTS.serif,
        fontSize: 20, fontWeight: 600,
        color: HB.textPrimary,
        letterSpacing: -0.2,
      }}>HarvestBook</div>
      <button onClick={onSettings} style={{
        width: 44, height: 44, border: 0, background: 'transparent',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        cursor: 'pointer', color: HB.textPrimary, borderRadius: 22,
      }}>
        <IconSettings size={22} color={HB.textPrimary} strokeWidth={1.7}/>
      </button>
    </div>
  );
}

function DateHeader() {
  return (
    <div style={{ padding: '4px 20px 14px' }}>
      <div style={{
        fontFamily: HB_FONTS.serif,
        fontSize: 30, fontWeight: 600,
        color: HB.textPrimary, lineHeight: 1.05,
        letterSpacing: -0.6,
      }}>Today</div>
      <div style={{
        fontSize: 13, color: HB.textSecondary, marginTop: 4,
        letterSpacing: 0.1,
      }}>Sun · May 17</div>
    </div>
  );
}

function SummaryCard({ minutes = 47, sessions = 3, books = 2 }) {
  return (
    <div style={{
      margin: '0 20px 16px',
      ...hbCard,
      padding: '22px 22px 20px',
      position: 'relative', overflow: 'hidden',
    }}>
      {/* faint horizontal rules to evoke paper */}
      <div aria-hidden style={{
        position: 'absolute', inset: 0,
        background: `repeating-linear-gradient(to bottom, transparent 0, transparent 23px, ${HB.surfaceVariant} 23px, ${HB.surfaceVariant} 24px)`,
        opacity: 0.35, pointerEvents: 'none',
      }} />
      <div style={{ position: 'relative' }}>
        <div style={{
          fontSize: 11, fontWeight: 700, letterSpacing: 1.4,
          color: HB.textSecondary, textTransform: 'uppercase',
        }}>Time read</div>
        <div style={{
          display: 'flex', alignItems: 'baseline', gap: 4,
          marginTop: 6,
          fontFamily: HB_FONTS.serif,
          color: HB.textPrimary, ...tnum,
        }}>
          <span style={{ fontSize: 56, fontWeight: 600, lineHeight: 1, letterSpacing: -1.8 }}>47</span>
          <span style={{ fontSize: 20, fontWeight: 500, color: HB.textSecondary, marginLeft: 4 }}>min</span>
        </div>
        <div style={{
          marginTop: 10, fontSize: 13, color: HB.textSecondary,
          display: 'flex', alignItems: 'center', gap: 8,
          ...tnum,
        }}>
          <span><strong style={{ color: HB.textPrimary, fontWeight: 600 }}>{sessions}</strong> sessions</span>
          <span style={{ color: HB.textTertiary }}>·</span>
          <span><strong style={{ color: HB.textPrimary, fontWeight: 600 }}>{books}</strong> books</span>
        </div>
      </div>
    </div>
  );
}

function WarningCard({ expanded, onToggle, onPick }) {
  return (
    <div style={{ margin: '0 20px 18px' }}>
      <button onClick={onToggle} style={{
        width: '100%', textAlign: 'left',
        border: `1px solid ${HB.warningSoft}`,
        background: '#FCF5DE',
        borderRadius: 12,
        padding: '10px 14px 10px 12px',
        display: 'flex', alignItems: 'center', gap: 10,
        cursor: 'pointer',
        fontFamily: HB_FONTS.sans,
        color: HB.textPrimary,
      }}>
        <IconAlert size={16} color={HB.warning} strokeWidth={2}/>
        <span style={{ flex: 1, fontSize: 13, fontWeight: 500 }}>1 session needs a book</span>
        <span style={{
          fontSize: 12, color: HB.warning, fontWeight: 600,
          display: 'flex', alignItems: 'center', gap: 2,
          transform: expanded ? 'rotate(180deg)' : 'rotate(0deg)',
          transition: 'transform .18s',
        }}>
          <IconChevD size={16} color={HB.warning}/>
        </span>
      </button>
      <div style={{
        maxHeight: expanded ? 200 : 0,
        opacity: expanded ? 1 : 0,
        overflow: 'hidden',
        transition: 'max-height .25s ease, opacity .2s, margin-top .25s',
        marginTop: expanded ? 8 : 0,
      }}>
        <div style={{
          ...hbCard,
          padding: '12px 14px',
          display: 'flex', alignItems: 'center', gap: 12,
        }}>
          <AppSquare app="kindle" size={36}/>
          <div style={{ flex: 1, minWidth: 0 }}>
            <div style={{ display: 'flex', alignItems: 'baseline', gap: 6 }}>
              <span style={{ fontWeight: 600, fontSize: 14 }}>Kindle</span>
              <span style={{ color: HB.textTertiary }}>·</span>
              <span style={{ ...tnum, fontSize: 14, fontWeight: 600 }}>23 min</span>
            </div>
            <div style={{ fontSize: 12, color: HB.textSecondary, marginTop: 2, ...tnum }}>
              10:05 → 10:28
            </div>
          </div>
          <button onClick={onPick} style={{
            border: `1px solid ${HB.accent}`,
            color: HB.accent, background: 'transparent',
            padding: '7px 14px', borderRadius: 999,
            fontSize: 13, fontWeight: 600,
            fontFamily: HB_FONTS.sans, cursor: 'pointer',
            display: 'flex', alignItems: 'center', gap: 4,
          }}>
            Pick <IconChevR size={14} color={HB.accent} strokeWidth={2.2}/>
          </button>
        </div>
      </div>
    </div>
  );
}

function SessionCard({ book, color, author, app, minutes, range }) {
  return (
    <div style={{
      ...hbCard,
      margin: '0 20px 10px',
      padding: '14px 14px',
      display: 'flex', gap: 14,
      alignItems: 'flex-start',
    }}>
      <BookCover title={book} color={color} size={56}/>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{
          fontFamily: HB_FONTS.serif, fontSize: 16, fontWeight: 600,
          color: HB.textPrimary, lineHeight: 1.2,
          textOverflow: 'ellipsis', overflow: 'hidden', whiteSpace: 'nowrap',
        }}>{book}</div>
        <div style={{ fontSize: 12, color: HB.textSecondary, marginTop: 2 }}>{author}</div>
        <div style={{ height: 8 }} />
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <AppChip app={app} />
          <span style={{ color: HB.textTertiary, fontSize: 12 }}>·</span>
          <span style={{ ...tnum, fontSize: 13, fontWeight: 600, color: HB.textPrimary }}>{minutes} min</span>
        </div>
        <div style={{
          fontSize: 12, color: HB.textTertiary, marginTop: 4, ...tnum,
        }}>{range}</div>
      </div>
    </div>
  );
}

function TodayDefaultScreen() {
  const [expanded, setExpanded] = React.useState(true);
  const [tab, setTab] = React.useState('today');
  return (
    <PhoneFrame>
      <TodayAppBar />
      <div style={{ flex: 1, overflowY: 'auto', paddingBottom: 12 }}>
        <DateHeader />
        <SummaryCard />
        <WarningCard expanded={expanded} onToggle={() => setExpanded(e => !e)} />
        <SectionHeader>Sessions</SectionHeader>
        <SessionCard
          book="Project Hail Mary" color="#7B1E1E" author="Andy Weir"
          app="kindle" minutes={18} range="08:42 → 09:00"
        />
        <SessionCard
          book="The Three-Body Problem" color="#1F3A5F" author="Cixin Liu"
          app="libby" minutes={6} range="07:55 → 08:01"
        />
        <div style={{ height: 8 }} />
      </div>
      <BottomNav active={tab} onChange={setTab} />
    </PhoneFrame>
  );
}

function TodayEmptyScreen() {
  const [tab, setTab] = React.useState('today');
  return (
    <PhoneFrame>
      <TodayAppBar />
      <div style={{ flex: 1, overflowY: 'auto', display: 'flex', flexDirection: 'column' }}>
        <DateHeader />
        <div style={{
          flex: 1, display: 'flex', flexDirection: 'column',
          alignItems: 'center', justifyContent: 'center',
          padding: '24px 36px 48px', textAlign: 'center',
        }}>
          {/* book glyph */}
          <div style={{
            width: 88, height: 88, borderRadius: 22,
            background: HB.surface, border: `1px solid ${HB.border}`,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            marginBottom: 22,
          }}>
            <svg width="44" height="44" viewBox="0 0 24 24" fill="none"
                 stroke={HB.accent} strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
              <path d="M3 5.5 C 6 5.5, 9 6, 12 7.5 C 15 6, 18 5.5, 21 5.5 L21 18.2 C 18 18.2, 15 18.7, 12 20.2 C 9 18.7, 6 18.2, 3 18.2 Z"/>
              <path d="M12 7.5 V 20.2"/>
            </svg>
          </div>
          <div style={{
            fontFamily: HB_FONTS.serif, fontSize: 22, fontWeight: 600,
            color: HB.textPrimary, marginBottom: 10, letterSpacing: -0.3,
            lineHeight: 1.25, textWrap: 'balance',
          }}>No reading tracked yet</div>
          <div style={{
            fontSize: 14, color: HB.textSecondary,
            lineHeight: 1.45, textWrap: 'pretty', maxWidth: 260,
          }}>
            Open Kindle, Libby, or one of your tracked apps. We'll detect it.
          </div>
        </div>
        <div style={{
          padding: '0 20px 20px',
          display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
          fontSize: 12, color: HB.textTertiary,
        }}>
          <IconClock size={13} color={HB.textTertiary}/>
          <span>Tracking Kindle, Libby</span>
          <span style={{ color: HB.border }}>·</span>
          <button style={{
            border: 0, background: 'transparent', color: HB.accent,
            fontWeight: 600, fontSize: 12, cursor: 'pointer',
            padding: 0, fontFamily: HB_FONTS.sans,
          }}>manage →</button>
        </div>
      </div>
      <BottomNav active={tab} onChange={setTab} />
    </PhoneFrame>
  );
}

Object.assign(window, { TodayDefaultScreen, TodayEmptyScreen });
