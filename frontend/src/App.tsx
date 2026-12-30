import { BrowserRouter, Routes, Route } from 'react-router'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import AnalyticsPage from './pages/AnalyticsPage'
import { AuthProvider } from './auth/AuthProvider'
import { GuestRoute, ProtectedRoute } from './auth/RouteGuards'
import MainLayout from './layouts/MainLayout'
import ManageAccountPage from './pages/ManageAccountPage'

function App() {

  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>

          <Route element={<MainLayout/>}>

            <Route path="/" element={<HomePage />} />

            <Route element={<GuestRoute/>}>
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
            </Route>

            <Route element={<ProtectedRoute/>}>
              <Route path="/analytics" element={<AnalyticsPage />} />
              <Route path="/account" element={<ManageAccountPage/>} />
            </Route>

          </Route>

        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App