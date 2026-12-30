import { useEffect, useState, type ReactNode} from 'react'
import {Box, CircularProgress} from '@mui/material'
import * as api from './api'
import { AuthContext } from './useAuth'


// Holds "who is logged in" for the whole app
export function AuthProvider({children}: { children: ReactNode}) {
    const [user, setUser] = useState<api.User | null>(null)
    const [loading, setLoading] = useState(true)

    // React's state is lost on refresh but the cookie isn't, so ask the
    // backend who we are when the app starts
    useEffect(() => {
        api.fetchMe().then(setUser).catch(() => setUser(null)).finally(() => setLoading(false))
    }, [])
    
    async function login(username:string, password: string) {
        await api.login(username, password)
        setUser(await api.fetchMe())
        
    }

    async function logout() {
        await api.logout()
        setUser(null)
    }

    // The session can end while the page is open (it timed out, or the password
    // was changed on another device). Clear the user so ProtectedRoute sends
    // them to /login instead of leaving them on a page that no longer works.
    async function clearUserIfExpired(action: Promise<void>) {
        try {
            await action
        } catch (err) {
            if (err instanceof api.SessionExpiredError) setUser(null)
            throw err
        }
    }

    function changePassword(currentPassword: string, newPassword: string) {
        return clearUserIfExpired(api.changePassword(currentPassword, newPassword))
    }

    async function deleteAccount(password: string){
        await clearUserIfExpired(api.deleteAccount(password))
        setUser(null)
    }

    // Wait for the answer, or a logged-in user would briefly see the login page
    if(loading){
        return (
            <Box sx={{display: 'flex', justifyContent: 'center', mt: 8}}>
                <CircularProgress aria-label='Loading'/>
            </Box>
        )
    }

    return <AuthContext value={{user, login, logout, changePassword, deleteAccount}}>{children}</AuthContext>
}