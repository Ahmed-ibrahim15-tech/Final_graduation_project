import { createBrowserRouter, RouterProvider, Navigate, Outlet } from 'react-router-dom'
import { ThemeProvider } from './store/ThemeProvider'
import { AppStore } from './store/AppStore'
import { AppLayout } from './routes/app-layout'
import { Login } from './routes/login'
import { Signup } from './routes/signup'
import { Overview } from './routes/overview'
import { Activity } from './routes/activity'
import { Analytics } from './routes/analytics'
import { Budgets } from './routes/budgets'
import { AskFin } from './routes/ask-fin'
import { Accounts } from './routes/accounts'
import { Settings } from './routes/settings'

/* AppStore must be inside RouterProvider (it uses useNavigate).
   RootLayout wraps all routes with AppStore. */
function RootLayout() {
  return (
    <AppStore>
      <Outlet />
    </AppStore>
  )
}

const router = createBrowserRouter([
  {
    element: <RootLayout />,
    children: [
      { path: '/login',  element: <Login /> },
      { path: '/signup', element: <Signup /> },
      {
        element: <AppLayout />,
        children: [
          { index: true, element: <Navigate to="/overview" replace /> },
          { path: '/overview',  element: <Overview /> },
          { path: '/activity',  element: <Activity /> },
          { path: '/analytics', element: <Analytics /> },
          { path: '/budgets',   element: <Budgets /> },
          { path: '/ask-fin',   element: <AskFin /> },
          { path: '/accounts',  element: <Accounts /> },
          { path: '/settings',  element: <Settings /> },
        ],
      },
      { path: '*', element: <Navigate to="/login" replace /> },
    ],
  },
])

export function App() {
  return (
    <ThemeProvider>
      <RouterProvider router={router} />
    </ThemeProvider>
  )
}
