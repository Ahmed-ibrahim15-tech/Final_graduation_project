import { useState } from 'react'
import { Screen, PageHead } from '../components/dashboard/Screen'
import { Card } from '../components/ui/Card'
import { Button } from '../components/ui/Button'
import { Icon } from '../components/ui/Icon'
import { Switch } from '../components/ui/Switch'
import { Pill } from '../components/ui/Pill'
import { Avatar } from '../components/ui/Avatar'
import { useOF } from '../hooks/useOF'
import { useTheme } from '../store/ThemeProvider'
import { ACCENTS } from '../lib/tokens'
import type { AccentKey } from '../types'

function SectionLabel({ children }: { children: string }) {
  return <p className="t-label text-on-surface-faint ml-1 mb-3">{children}</p>
}

function SettingRow({
  icon,
  label,
  desc,
  end,
  last,
}: {
  icon: string
  label: string
  desc?: string
  end?: React.ReactNode
  last?: boolean
}) {
  return (
    <div className={`flex items-center gap-4 py-4 ${last ? '' : 'border-b border-hairline'}`}>
      <span className="w-10 h-10 rounded-[12px] bg-surface-high flex items-center justify-center shrink-0">
        <Icon name={icon} size={20} className="text-on-surface-variant" />
      </span>
      <div className="flex-1 min-w-0">
        <p className="t-title text-on-surface">{label}</p>
        {desc && <p className="t-bodysm text-on-surface-faint">{desc}</p>}
      </div>
      {end}
    </div>
  )
}

export function Settings() {
  const { logout, user, showToast, dark } = useOF()
  const { setDark, accent, setAccent } = useTheme()

  const [bills, setBills] = useState(true)
  const [large, setLarge] = useState(true)
  const [weekly, setWeekly] = useState(false)
  const [nudges, setNudges] = useState(true)
  const [sms, setSms] = useState(true)
  const [biometric, setBiometric] = useState(true)

  return (
    <Screen>
      <PageHead title="Settings" subtitle="Manage your profile, appearance, and preferences" />

      <div className="grid grid-cols-1 lg:grid-cols-[1.1fr_1fr] gap-6 items-start">
        {/* Left column */}
        <div className="flex flex-col gap-6">
          <div>
            <SectionLabel>PROFILE</SectionLabel>
            <Card className="p-6">
              <div className="flex items-center gap-[18px]">
                <Avatar initials={user.initials} size={64} />
                <div className="flex-1 min-w-0">
                  <div className="t-h2 text-on-surface">{user.name}</div>
                  <div className="t-body text-on-surface-faint">{user.email}</div>
                  <div className="t-bodysm text-on-surface-faint mt-0.5">{user.joined}</div>
                </div>
                <Button variant="outlined" onClick={() => showToast('Edit profile — demo only', 'edit')}>
                  <Icon name="edit" size={16} />
                  Edit
                </Button>
              </div>
            </Card>
          </div>

          <div>
            <SectionLabel>NOTIFICATIONS</SectionLabel>
            <Card className="px-5">
              <SettingRow icon="event_upcoming" label="Bill reminders" desc="Before a recurring charge is due" end={<Switch checked={bills} onChange={setBills} />} />
              <SettingRow icon="payments" label="Large purchase alerts" desc="When a charge is unusually high" end={<Switch checked={large} onChange={setLarge} />} />
              <SettingRow icon="summarize" label="Weekly summary" desc="Every Sunday morning" end={<Switch checked={weekly} onChange={setWeekly} />} />
              <SettingRow icon="auto_awesome" label="Fin nudges" desc="Proactive saving tips" last end={<Switch checked={nudges} onChange={setNudges} />} />
            </Card>
          </div>
        </div>

        {/* Right column */}
        <div className="flex flex-col gap-6">
          <div>
            <SectionLabel>APPEARANCE</SectionLabel>
            <Card className="px-5">
              <SettingRow
                icon={dark ? 'dark_mode' : 'light_mode'}
                label="Dark mode"
                desc="Easier on the eyes at night"
                end={<Switch id="dark-mode" checked={dark} onChange={setDark} aria-label="Dark mode" />}
              />
              <div className="pt-4 pb-1">
                <div className="t-title text-on-surface mb-1">Accent color</div>
                <div className="t-bodysm text-on-surface-faint mb-3.5">Tints charts, highlights, and actions</div>
                <div className="flex gap-3">
                  {(Object.keys(ACCENTS) as AccentKey[]).map(key => {
                    const a = ACCENTS[key]
                    const active = accent === key
                    return (
                      <button
                        key={key}
                        data-accent={key}
                        aria-pressed={active}
                        aria-label={`${a.label} accent`}
                        onClick={() => setAccent(key)}
                        className="state flex-1 h-[60px] rounded-[16px] bg-surface-container flex flex-col items-center justify-center gap-1.5"
                        style={{ border: `2px solid ${active ? 'var(--on-surface)' : 'var(--outline-variant)'}` }}
                      >
                        <span className="w-[22px] h-[22px] rounded-full" style={{ background: a.swatch }} />
                        <span className="t-micro text-on-surface-variant" style={{ fontSize: 9.5 }}>{a.label}</span>
                      </button>
                    )
                  })}
                </div>
              </div>
            </Card>
          </div>

          <div>
            <SectionLabel>PREFERENCES & PRIVACY</SectionLabel>
            <Card className="px-5">
              <SettingRow icon="sms" label="SMS auto-parsing" desc="Read bank texts to track spending" end={<Switch checked={sms} onChange={setSms} />} />
              <SettingRow icon="fingerprint" label="Biometric lock" desc="Require Face ID to open" end={<Switch checked={biometric} onChange={setBiometric} />} />
              <SettingRow icon="currency_exchange" label="Currency" desc="Egyptian Pound" end={<Pill>EGP · E£</Pill>} />
              <SettingRow
                icon="ios_share"
                label="Export data"
                desc="Download a CSV of your transactions"
                last
                end={<Button variant="outlined" size="sm" onClick={() => showToast('Export started — demo only', 'download')}>Export</Button>}
              />
            </Card>
          </div>

          <Button variant="outlined" onClick={logout} className="w-full" style={{ color: 'var(--negative)' }}>
            <Icon name="logout" size={18} />
            Log out
          </Button>
        </div>
      </div>
    </Screen>
  )
}
