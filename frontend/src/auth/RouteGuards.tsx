import { Navigate, Outlet } from 'react-router'
import { useAuth } from './useAuth'

// These guards only decide what the user SEES. The real protection is
// .anyRequest().authenticated() in SecurityConfig, because anyone can edit
// JavaScript in their own browser.
//
// <Outlet /> renders whichever child route matched the URL.

// Logged-in users only
export function ProtectedRoute() {
    const { user } = useAuth()
    return user ? <Outlet /> : <Navigate to="/login" replace />
}

// Logged-out users only (no point showing the login page to someone logged in)
export function GuestRoute() {
    const {user} = useAuth()
    return user ? <Navigate to="/" replace /> : <Outlet />
}