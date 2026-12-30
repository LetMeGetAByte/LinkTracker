// Every call to the backend's auth endpoints lives here.

export type User = {username: string}

// Returns the logged-in user, or null if there is no valid session.
// The browser sends the session cookie for us.
export async function fetchMe(): Promise<User | null> {
    const res = await fetch('/api/auth/me')
    if (res.status === 401) return null
    if (!res.ok) throw new Error('Could not reach the server')
    return res.json()
}

function readCsrfToken() {
    return document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/)?.[1]
}

async function post(url:string, body?: BodyInit, contentType?: string) {
    // Any GET makes Spring send the CSRF cookie, so do one if it's missing
    // (for example right after logout, which clears it)
    if(!readCsrfToken()) await fetchMe()
    
    const headers: Record<string, string> = {
        'X-XSRF-TOKEN': readCsrfToken() ?? '',
    }
    if (contentType) headers['Content-Type'] = contentType
    return fetch(url, {method: 'POST', headers, body})
}

export async function register(username:string, password: string) {
    const res = await post(
        '/api/auth/register',
        JSON.stringify({username, password}),
        'application/json',
    )
    if(!res.ok) {
        // Show the backend's message, e.g. "That username is already taken"
        const data = await res.json().catch(() => null)
        throw new Error(data?.message ?? 'Registration failed')
    }
}

export async function login(username:string, password: string) {
    // Spring's form login expects form data, not JSON.
    // URLSearchParams sets the right content type automatically.
    const res = await post('/api/auth/login', new URLSearchParams({username, password}))
    if(res.status === 401) throw new Error('Wrong username or password')
    if(!res.ok) throw new Error('Login failed')
}

export async function logout() {
    const res = await post('/api/auth/logout')
    if (!res.ok) throw new Error('Logout failed')
}

// Lets AuthProvider tell "you were logged out" apart from other failures
export class SessionExpiredError extends Error {}

// Shared by the two account actions below: send JSON, throw if it failed
async function postAccountAction(url:string, body:object, fallback: string) {
    const res = await post(url, JSON.stringify(body), 'application/json')
    if(res.status === 401) throw new SessionExpiredError('Your session has expired. Please log in again.')
    if(!res.ok) {
        // Show the backend's message, e.g. "Your current password is incorrect"
        const data = await res.json().catch(() => null)
        throw new Error(data?.message ?? fallback)
    }
    
}

export function changePassword(currentPassword: string, newPassword: string){
    return postAccountAction(
        '/api/auth/change-password',
        { currentPassword, newPassword},
        'Could not change password',
    )
}

export function deleteAccount(password: string){
    return postAccountAction('/api/auth/delete-account', {password}, 'Could not delete account')
}
