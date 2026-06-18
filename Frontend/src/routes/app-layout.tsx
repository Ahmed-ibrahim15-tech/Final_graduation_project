import { Navigate, Outlet } from 'react-router-dom'
import { useOF } from '../hooks/useOF'
import { Sidebar } from '../components/shell/Sidebar'
import { Topbar } from '../components/shell/Topbar'
import { BottomNav } from '../components/shell/BottomNav'
import { Overlays } from '../components/overlays/Overlays'

export function AppLayout() {
  const { authed, booting } = useOF()

  if (booting) {
    return (
      <div className="min-h-dvh flex items-center justify-center bg-background">
        <div className="flex flex-col items-center gap-3 text-on-surface-faint">
          <span className="material-symbols-rounded animate-spin" style={{ fontSize: 32 }}>progress_activity</span>
          <span className="t-bodysm">Loading…</span>
        </div>
      </div>
    )
  }

  if (!authed) return <Navigate to="/login" replace />

  return (
    <div className="flex h-dvh overflow-hidden bg-background">
      <Sidebar />
      <div className="flex flex-col flex-1 min-w-0 overflow-hidden">
        <Topbar />
        <div className="flex-1 overflow-y-auto scroll pb-16 lg:pb-0">
          <Outlet />
        </div>
      </div>
      <BottomNav />
      <Overlays />
    </div>
  )
}
