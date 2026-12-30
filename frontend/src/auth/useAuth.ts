import { createContext, useContext } from 'react'
import type { User } from './api'

type AuthContextValue = {
    user: User | null
    login: (username: string, password: string) => Promise<void>
    logout: () => Promise<void>
    changePassword: (currentPassword: string, newPassword: string) => Promise<void>
    deleteAccount: (password: string) => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)

// Any component can call useAuth() to get the current user
export function useAuth() {
    const value = useContext(AuthContext)
    if (!value) throw new Error('useAuth must be used inside <AuthProvider>')
    return value
}