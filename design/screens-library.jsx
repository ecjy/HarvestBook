// Library + Book Detail screens.

function LibraryAppBar({ onAdd }) {
  return (
    <div style={{
      flexShrink: 0, height: 56,
      display: 'flex', alignItems: 'center',
      padding: '0 8px 0 20px', background: HB.bg,
    }}>
      <div style={{
        flex: 1,
        fontFamily: HB_FONTS.serif,
        fontSize: 22, fontWeight: 600,
        color: HB.textPrimary, letterSpacing: -0.3,
      }}>Library</div>
      <button onClick={onAdd} style={{
        width: 44, height: 44, border: 0, background: 'transparent',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        cursor: 'pointer', color: HB.textPrimary, borderRadius: 22,
      }}>
        <IconPlus size={22} color={HB.textPrimary} strokeWidth={1.8}/>
      </button>
    </div>
  );
}

function SearchBar() {
  return (
    <div style={{
      margin: '4px 20px 18px',
      height: 44, borderRadius: 999,
      background: HB.surface, border: `1px solid ${HB.border}`,
      display: 'flex', alignItems: 'center',
      padding: '0 16px', gap: 10,
    }}>
      <IconSearch size={16} color={HB.textSecondary} strokeWidth={1.8}/>
      <span style={{
        flex: 1, fontSize: 14, color: HB.textTertiary, fontWeight: 500,
      }}>Search books</span>
    </div>
  );
}

function BookListCard({ title, color, author, minutes, total, sessions, last, longest, focus }) {
  const pct = Math.min(100, Math.round((minutes / longest) * 100));
  return (
    <div style={{
      ...hbCard,
      margin: '0 20px 10px',
      padding: 14,
      display: 'flex', gap: 14,
      ...(focus ? { boxShadow: `0 0 0 2px ${HB.accentSofter}`, borderColor: HB.accentSoft } : {}),
    }}>
      <BookCover title={title} color={color} size={64}/>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{
          fontFamily: HB_FONTS.serif, fontSize: 16, fontWeight: 600,
          color: HB.textPrimary, lineHeight: 1.2,
          whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis',
        }}>{title}</div>
        <div style={{ fontSize: 12, color: HB.textSecondary, marginTop: 2 }}>{author}</div>
        <div style={{ marginTop: 12, display: 'flex', alignItems: 'center', gap: 10 }}>
          <div style={{
            flex: 1, height: 4, borderRadius: 2,
            background: HB.surfaceVariant, overflow: 'hidden',
          }}>
            <div style={{
              width: `${pct}%`, height: '100%',
              background: HB.accent, borderRadius: 2,
              transition: 'width .3s',
            }} />
          </div>
          <span style={{
            ...tnum, fontSize: 13, fontWeight: 600,
            color: HB.textPrimary, letterSpacing: -0.2,
          }}>{total}</span>
        </div>
        <div style={{
          fontSize: 12, color: HB.textTertiary, marginTop: 6, ...tnum,
        }}>
          {sessions} sessions · last {last}
        </div>
      </div>
    </div>
  );
}

function LibraryScreen() {
  const [tab, setTab] = React.useState('library');
  // longest in this library list (used to scale progress bars):
  const longest = 252; // ~4h 12m
  return (
    <PhoneFrame>
      <LibraryAppBar />
      <div style={{ flex: 1, overflowY: 'auto', position: 'relative' }}>
        <SearchBar />
        <SectionHeader>Currently reading</SectionHeader>
        <BookListCard
          title="Project Hail Mary" color="#7B1E1E" author="Andy Weir"
          minutes={252} total="4h 12m"
          sessions={8} last="today" longest={longest}
          focus
        />
        <BookListCard
          title="The Three-Body Problem" color="#1F3A5F" author="Cixin Liu"
          minutes={107} total="1h 47m"
          sessions={3} last="today" longest={longest}
        />
        <div style={{ height: 16 }} />
        <SectionHeader>Older</SectionHeader>
        <BookListCard
          title="Dune" color="#3D2817" author="Frank Herbert"
          minutes={252} total="23h 04m"
          sessions={41} last="3 weeks ago" longest={252}
        />
        <div style={{ height: 80 }} />
        {/* FAB */}
        <button style={{
          position: 'absolute', bottom: 20, right: 20,
          width: 56, height: 56, borderRadius: 18,
          background: HB.accent, color: '#FFFEF9',
          border: 0, cursor: 'pointer',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          boxShadow: '0 6px 16px rgba(139, 90, 43, 0.32), 0 2px 4px rgba(139, 90, 43, 0.2)',
        }}>
          <IconPlus size={26} color="#FFFEF9" strokeWidth={2}/>
        </button>
      </div>
      <BottomNav active={tab} onChange={setTab} />
    </PhoneFrame>
  );
}

// ── Book Detail ──

function DetailAppBar({ title }) {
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
        flex: 1,
        fontFamily: HB_FONTS.serif,
        fontSize: 17, fontWeight: 600,
        color: HB.textPrimary, letterSpacing: -0.2,
        whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis',
        paddingRight: 4,
      }}>{title}</div>
      <button style={{
        width: 44, height: 44, border: 0, background: 'transparent',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        cursor: 'pointer', color: HB.textPrimary, borderRadius: 22,
      }}>
        <IconMore size={22} color={HB.textPrimary}/>
      </button>
    </div>
  );
}

function StatCell({ value, label }) {
  return (
    <div style={{
      flex: 1, padding: '14px 8px 12px', textAlign: 'center',
      ...hbCard,
      display: 'flex', flexDirection: 'column',
      alignItems: 'center', justifyContent: 'center',
      minHeight: 72,
    }}>
      <div style={{
        fontFamily: HB_FONTS.serif,
        fontSize: 20, fontWeight: 600,
        color: HB.textPrimary, lineHeight: 1.1,
        letterSpacing: -0.4, ...tnum,
        whiteSpace: 'nowrap',
      }}>{value}</div>
      <div style={{
        fontSize: 10, fontWeight: 700, letterSpacing: 1.2,
        textTransform: 'uppercase',
        color: HB.textSecondary, marginTop: 6,
      }}>{label}</div>
    </div>
  );
}

function MiniSessionCard({ app, minutes, range }) {
  return (
    <div style={{
      ...hbCard,
      margin: '0 20px 8px',
      padding: '12px 14px',
      display: 'flex', alignItems: 'center', gap: 12,
    }}>
      <AppSquare app={app} size={32}/>
      <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          <span style={{ fontSize: 14, fontWeight: 600 }}>
            {app === 'kindle' ? 'Kindle' : app === 'libby' ? 'Libby' : 'Kobo'}
          </span>
          <span style={{ color: HB.textTertiary }}>·</span>
          <span style={{ ...tnum, fontSize: 14, fontWeight: 600 }}>{minutes} min</span>
        </div>
        <div style={{ fontSize: 12, color: HB.textSecondary, marginTop: 2, ...tnum }}>
          {range}
        </div>
      </div>
    </div>
  );
}

function DateGroupLabel({ children }) {
  return (
    <div style={{
      fontSize: 12, fontWeight: 600, color: HB.textSecondary,
      padding: '12px 20px 8px',
      letterSpacing: 0.1,
    }}>{children}</div>
  );
}

function BookDetailScreen() {
  return (
    <PhoneFrame>
      <DetailAppBar title="Project Hail Mary" />
      <div style={{ flex: 1, overflowY: 'auto', paddingBottom: 16 }}>
        {/* Hero */}
        <div style={{
          display: 'flex', flexDirection: 'column', alignItems: 'center',
          padding: '4px 20px 18px',
        }}>
          <BookCover title="Project Hail Mary" color="#7B1E1E" size={108} />
          <div style={{
            fontFamily: HB_FONTS.serif, fontSize: 22, fontWeight: 600,
            color: HB.textPrimary, marginTop: 16, letterSpacing: -0.3,
            textAlign: 'center', lineHeight: 1.2, textWrap: 'balance',
            maxWidth: 260,
          }}>Project Hail Mary</div>
          <div style={{
            fontSize: 13, color: HB.textSecondary, marginTop: 6,
          }}>Andy Weir</div>
        </div>
        {/* stats */}
        <div style={{
          padding: '0 20px 18px',
          display: 'flex', gap: 8, alignItems: 'stretch',
        }}>
          <StatCell value="4h 12m" label="total" />
          <StatCell value="8" label="sessions" />
          <StatCell value="today" label="last" />
        </div>
        <SectionHeader>Sessions</SectionHeader>
        <DateGroupLabel>Today</DateGroupLabel>
        <MiniSessionCard app="kindle" minutes={18} range="08:42 → 09:00" />
        <DateGroupLabel>Yesterday</DateGroupLabel>
        <MiniSessionCard app="kindle" minutes={42} range="21:18 → 22:00" />
        <MiniSessionCard app="kindle" minutes={9} range="07:51 → 08:00" />
        <DateGroupLabel>May 14</DateGroupLabel>
        <MiniSessionCard app="kindle" minutes={27} range="22:03 → 22:30" />
        <MiniSessionCard app="libby" minutes={14} range="12:46 → 13:00" />
      </div>
    </PhoneFrame>
  );
}

Object.assign(window, { LibraryScreen, BookDetailScreen });
