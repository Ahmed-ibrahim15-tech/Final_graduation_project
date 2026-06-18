import { Icon } from '../ui/Icon'

interface ToastProps {
  msg: string
  icon?: string
  onDismiss: () => void
}

export function Toast({ msg, icon = 'check_circle', onDismiss }: ToastProps) {
  return (
    <div
      className="fixed bottom-20 sm:bottom-6 left-1/2 z-[60] flex items-center gap-3 px-4 py-3 rounded-full t-body text-inverse-on-surface cursor-pointer"
      style={{
        transform: 'translateX(-50%)',
        background: 'var(--inverse-surface)',
        animation: 'toastIn .3s var(--spring)',
        boxShadow: 'var(--shadow-lg)',
        whiteSpace: 'nowrap',
      }}
      onClick={onDismiss}
      role="status"
      aria-live="polite"
    >
      <Icon name={icon} size={20} color="var(--inverse-on-surface)" />
      <span>{msg}</span>
    </div>
  )
}
