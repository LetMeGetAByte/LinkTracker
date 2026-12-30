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

    async function deleteAccount(password: string){
        await api.deleteAccount(password)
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

    return <AuthContext value={{user, login, logout, deleteAccount}}>{children}</AuthContext>
}