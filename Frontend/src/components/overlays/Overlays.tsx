import { useOF } from '../../hooks/useOF'
import { Toast } from './Toast'
import { AddTransactionModal } from './AddTransactionModal'
import { TxDetailDrawer } from './TxDetailDrawer'
import { EditBudgetModal } from './EditBudgetModal'
import { NewGoalModal } from './NewGoalModal'
import { LinkAccountModal } from './LinkAccountModal'

export function Overlays() {
  const {
    toast, clearToast,
    addOpen, setAddOpen,
    openTx, setOpenTx,
    editBudgetCat, setEditBudgetCat,
    newGoalOpen, setNewGoalOpen,
    linkOpen, setLinkOpen,
  } = useOF()

  return (
    <>
      {toast && (
        <Toast key={toast.key} msg={toast.msg} icon={toast.icon} onDismiss={clearToast} />
      )}
      <AddTransactionModal open={addOpen} onClose={() => setAddOpen(false)} />
      <TxDetailDrawer
        open={openTx !== null}
        tx={openTx}
        onClose={() => setOpenTx(null)}
      />
      <EditBudgetModal
        open={editBudgetCat !== null}
        cat={editBudgetCat}
        onClose={() => setEditBudgetCat(null)}
      />
      <NewGoalModal open={newGoalOpen} onClose={() => setNewGoalOpen(false)} />
      <LinkAccountModal open={linkOpen} onClose={() => setLinkOpen(false)} />
    </>
  )
}
