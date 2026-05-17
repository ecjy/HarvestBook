// Attribution bottom sheet — shown over a dimmed Today screen.

function RadioBookRow({ checked, title, author, color, onClick, last }) {
  return (
    <button onClick={onClick} style={{
      width: '100%', textAlign: 'left',
      background: 'transparent', cursor: 'pointer',
      border: 0,
      padding: '12px 14px',
      display: 'flex', alignItems: 'center', gap: 12,
      borderBottom: last ? 'none' : `1px solid ${HB.surfaceVariant}`,
      fontFamily: HB_FONTS.sans,
    }}>
      <Radio checked={checked}/>
      <BookCover title={title} color={color} size={36}/>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{
          fontFamily: HB_FONTS.serif, fontSize: 15, fontWeight: 600,
          color: HB.textPrimary, lineHeight: 1.2,
          whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis',
        }}>{title}</div>
        <div style={{ fontSize: 12, color: HB.textSecondary, marginTop: 2 }}>{author}</div>
      </div>
    </button>
  );
}

function AttributionSheetScreen() {
  const [selected, setSelected] = React.useState('phm');
  return (
    <PhoneFrame>
      {/* Dimmed Today underneath */}
      <div style={{ flex: 1, overflow: 'hidden', position: 'relative' }}>
        <div style={{
          position: 'absolute', inset: 0, overflow: 'hidden',
          display: 'flex', flexDirection: 'column',
        }}>
          <TodayAppBar />
          <DateHeader />
          <SummaryCard />
          <div style={{
            ...hbCard,
            margin: '0 20px 0',
            padding: '12px 14px',
            display: 'flex', alignItems: 'center', gap: 12,
            borderColor: HB.warningSoft,
            background: '#FCF5DE',
          }}>
            <IconAlert size={16} color={HB.warning} strokeWidth={2}/>
            <span style={{ flex: 1, fontSize: 13, fontWeight: 500 }}>1 session needs a book</span>
          </div>
        </div>
        {/* scrim */}
        <div style={{
          position: 'absolute', inset: 0,
          background: HB.scrim, backdropFilter: 'blur(1px)',
        }} />
        {/* sheet */}
        <div style={{
          position: 'absolute', left: 0, right: 0, bottom: 0,
          background: HB.surface,
          borderTopLeftRadius: 24, borderTopRightRadius: 24,
          boxShadow: '0 -10px 40px rgba(28,24,20,0.18)',
          maxHeight: '88%',
          display: 'flex', flexDirection: 'column',
          overflow: 'hidden',
        }}>
          {/* drag handle */}
          <div style={{
            display: 'flex', justifyContent: 'center', padding: '10px 0 4px',
          }}>
            <div style={{
              width: 36, height: 4, borderRadius: 2,
              background: HB.surfaceVariant,
            }} />
          </div>

          <div style={{ padding: '6px 20px 4px' }}>
            <div style={{
              fontFamily: HB_FONTS.serif, fontSize: 20, fontWeight: 600,
              color: HB.textPrimary, letterSpacing: -0.3,
            }}>What did you read?</div>
          </div>

          {/* session meta */}
          <div style={{
            margin: '10px 20px 14px',
            padding: '12px 14px',
            background: HB.bg,
            border: `1px solid ${HB.surfaceVariant}`,
            borderRadius: 12,
            display: 'flex', alignItems: 'center', gap: 12,
          }}>
            <AppSquare app="kindle" size={36}/>
            <div style={{ flex: 1 }}>
              <div style={{ display: 'flex', alignItems: 'baseline', gap: 6 }}>
                <span style={{ fontSize: 14, fontWeight: 600 }}>Kindle</span>
                <span style={{ color: HB.textTertiary }}>·</span>
                <span style={{ ...tnum, fontSize: 14, fontWeight: 600 }}>23 min</span>
              </div>
              <div style={{ fontSize: 12, color: HB.textSecondary, marginTop: 2, ...tnum }}>
                Today, 10:05 → 10:28
              </div>
            </div>
          </div>

          {/* scrollable list */}
          <div style={{ flex: 1, overflowY: 'auto', paddingBottom: 8 }}>
            <SectionHeader>Last book in Kindle</SectionHeader>
            <div style={{
              margin: '0 20px 14px',
              ...hbCard,
              borderColor: selected === 'phm' ? HB.accentSoft : HB.border,
              background: selected === 'phm' ? '#FBF5E9' : HB.surface,
              transition: 'background .15s, border-color .15s',
              overflow: 'hidden',
            }}>
              <RadioBookRow
                checked={selected === 'phm'}
                onClick={() => setSelected('phm')}
                title="Project Hail Mary" author="Andy Weir" color="#7B1E1E"
                last
              />
            </div>

            <SectionHeader>Your library</SectionHeader>
            <div style={{ margin: '0 20px 12px', ...hbCard, overflow: 'hidden' }}>
              <RadioBookRow
                checked={selected === '3bp'}
                onClick={() => setSelected('3bp')}
                title="The Three-Body Problem" author="Cixin Liu" color="#1F3A5F"
              />
              <RadioBookRow
                checked={selected === 'dune'}
                onClick={() => setSelected('dune')}
                title="Dune" author="Frank Herbert" color="#3D2817"
              />
              <RadioBookRow
                checked={selected === 'cot'}
                onClick={() => setSelected('cot')}
                title="Children of Time" author="Adrian Tchaikovsky" color="#2F5530"
                last
              />
            </div>

            <button style={{
              margin: '0 20px 12px',
              width: 'calc(100% - 40px)',
              background: 'transparent',
              border: `1.5px dashed ${HB.accentSoft}`,
              color: HB.accent,
              padding: '12px 14px',
              borderRadius: 12,
              cursor: 'pointer',
              fontFamily: HB_FONTS.sans,
              fontSize: 14, fontWeight: 600,
              display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
            }}>
              <IconPlus size={16} color={HB.accent} strokeWidth={2.2}/> Add new book
            </button>
          </div>

          {/* Bottom actions */}
          <div style={{
            padding: '12px 16px 18px',
            borderTop: `1px solid ${HB.surfaceVariant}`,
            display: 'flex', alignItems: 'center', justifyContent: 'space-between',
            gap: 12, background: HB.surface,
          }}>
            <TextButton style={{ padding: '12px 12px' }}>Wasn't reading</TextButton>
            <FilledButton style={{ padding: '12px 28px' }}>Confirm</FilledButton>
          </div>
        </div>
      </div>
    </PhoneFrame>
  );
}

Object.assign(window, { AttributionSheetScreen });
