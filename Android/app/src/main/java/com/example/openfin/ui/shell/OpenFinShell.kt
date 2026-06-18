package com.example.openfin.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.openfin.data.Tx
import com.example.openfin.feature.auth.data.AuthRepository
import com.example.openfin.feature.transactions.ui.TransactionsViewModel
import org.koin.compose.koinInject
import com.example.openfin.theme.AppIcon
import com.example.openfin.ui.account.AccountScreen
import com.example.openfin.ui.activity.ActivityScreen
import com.example.openfin.ui.activity.AddTransactionSheet
import com.example.openfin.ui.activity.TxDetailSheet
import com.example.openfin.ui.activity.TxEditSheet
import com.example.openfin.ui.analytics.AnalyticsScreen
import com.example.openfin.ui.analytics.BudgetsScreen
import com.example.openfin.ui.assistant.AssistantScreen
import com.example.openfin.ui.components.OpenFinNavBar
import com.example.openfin.ui.home.HomeScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/** The authenticated app shell: bottom nav + FAB + the active tab + overlays. */
@Composable
fun OpenFinShell(dark: Boolean, setDark: (Boolean) -> Unit, onLogout: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf("home") }
    var account by rememberSaveable { mutableStateOf(false) }

    val txVm: TransactionsViewModel = koinViewModel()
    val txState by txVm.state.collectAsStateWithLifecycle()
    val authRepository: AuthRepository = koinInject()
    val user by authRepository.currentUser.collectAsStateWithLifecycle(initialValue = null)

    var detailTx by remember { mutableStateOf<Tx?>(null) }
    var editTx by remember { mutableStateOf<Tx?>(null) }
    var addOpen by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snack: (String) -> Unit = { msg ->
        scope.launch { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar(msg) }
    }

    if (account) {
        AccountScreen(
            dark = dark, setDark = setDark,
            onBack = { account = false },
            onLogout = { account = false; onLogout() },
            onSnack = snack,
        )
        return
    }

    val cs = MaterialTheme.colorScheme
    Scaffold(
        containerColor = cs.surface,
        bottomBar = { OpenFinNavBar(active = tab, onChange = { tab = it }) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (tab == "home" || tab == "activity") {
                FloatingActionButton(
                    onClick = { addOpen = true },
                    containerColor = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer,
                    shape = RoundedCornerShape(22.dp),
                ) { AppIcon("add", size = 26.dp) }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            when (tab) {
                "home" -> HomeScreen(
                    contentPadding = inner,
                    go = { tab = it },
                    openAccount = { account = true },
                    openTx = { detailTx = it },
                    dark = dark, setDark = setDark,
                    tx = txState.transactions,
                    budgets = emptyList(),
                    user = user,
                    isRefreshing = txState.loading,
                    onRefresh = { txVm.refresh() },
                )
                "activity" -> ActivityScreen(
                    contentPadding = inner,
                    openTx = { detailTx = it },
                    tx = txState.transactions,
                    isRefreshing = txState.loading,
                    onRefresh = { txVm.refresh() },
                )
                "analytics" -> AnalyticsScreen(contentPadding = inner, onShare = { snack("Sharing your summary…") }, tx = txState.transactions)
                "budgets" -> BudgetsScreen(contentPadding = inner, onSnack = snack)
                "assistant" -> AssistantScreen(contentPadding = inner)
            }
        }
    }

    TxDetailSheet(
        tx = detailTx,
        onClose = { detailTx = null },
        onDelete = { txVm.deleteTransaction(it.id); snack("Transaction deleted") },
        onEdit = { editTx = it },
    )
    TxEditSheet(
        tx = editTx,
        expenseCategories = txState.expenseCategories,
        incomeCategories = txState.incomeCategories,
        onClose = { editTx = null },
        onSave = { id, categoryId, merchant, amount, note ->
            txVm.updateTransaction(id, categoryId, merchant, amount, note); snack("Transaction updated")
        },
    )
    AddTransactionSheet(
        open = addOpen,
        onClose = { addOpen = false },
        onCreate = { draft -> txVm.addTransaction(draft); snack("Transaction added") },
        expenseCategories = txState.expenseCategories,
        incomeCategories = txState.incomeCategories,
        accounts = txState.accounts,
    )
}
