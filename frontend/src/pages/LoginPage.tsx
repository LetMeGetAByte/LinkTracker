import { useAuth } from "../auth/useAuth";
import AuthLayout from "../layouts/AuthLayout";

import { useState, type SubmitEvent } from "react";
import { Alert, TextField } from "@mui/material";

export default function LoginPage() {
    const { login } = useAuth()
    const [username, setUsername] = useState("")
    const [password, setPassword] = useState("")
    const [error, setError] = useState("")

    async function handleSubmit(event: SubmitEvent) {
        event.preventDefault()
        setError("")
        try {
            // On success `user` gets set, and GuestRoute redirects us to "/"
            await login(username, password)
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong')
        }
    }

    return (
        <AuthLayout
            title="Welcome back"
            subtitle="Log in to see your links"
            submitLabel="Log in"
            onSubmit={handleSubmit}
            footerText="No account?"
            footerLinkLabel="Register"
            footerLinkTo="/register"
        >
            <TextField
                label="Username"
                autoComplete="username"
                required
                value={username}
                onChange={(e) => setUsername(e.target.value)}
            />
            <TextField
                label="Password"
                type="password"
                autoComplete="current-password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
            />
            {error && <Alert severity="error">{error}</Alert>}
        </AuthLayout>
    )
}
