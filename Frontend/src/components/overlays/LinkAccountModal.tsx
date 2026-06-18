import { Modal } from './Modal'
import { useOF } from '../../hooks/useOF'
import { LINKABLE } from '../../data/mock'

interface Props {
  open: boolean
  onClose: () => void
}

export function LinkAccountModal({ open, onClose }: Props) {
  const { linkAccount } = useOF()

  function handleSelect(bank: string) {
    onClose()
    linkAccount(bank)
  }

  return (
    <Modal open={open} onClose={onClose} title="Link Account" maxWidth={400}>
      <div className="p-6 flex flex-col gap-5">
        <div>
          <h2 className="t-h3 text-on-surface">Link a bank account</h2>
          <p className="t-body text-on-surface-variant mt-0.5">Select your bank to connect via SMS</p>
        </div>

        <div className="grid grid-cols-2 gap-3">
          {LINKABLE.map(b => (
            <button
              key={b.id}
              onClick={() => handleSelect(b.bank)}
              className="flex items-center gap-3 px-4 py-3 rounded-[16px] bg-surface-high hover:bg-primary-container/50 hover:text-primary transition-all duration-150 text-left"
            >
              <span className="text-2xl" aria-hidden="true">{b.icon}</span>
              <span className="t-body text-on-surface">{b.bank}</span>
            </button>
          ))}
        </div>

        <button
          onClick={onClose}
          className="t-label text-on-surface-variant hover:text-on-surface transition-colors duration-150 self-center"
        >
          Cancel
        </button>
      </div>
    </Modal>
  )
}
