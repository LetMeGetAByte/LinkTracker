import { register } from "../auth/api";
import AuthLayout from "../layouts/AuthLayout";

import { useState, type SubmitEvent } from "react";
import { useNavigate } from "react-router";
import { Alert, TextField } from "@mui/material";

export default function RegisterPage() {
    const navigate = useNavigate()
    const [username, setUsername] = useState("")
    const [password, setPassword] = useState("")
    const [error, setError] = useState("")
    const [confirm, setConfirm] = useState("")
    const mismatch = confirm !== "" && password !== confirm

    async function handleSubmit(event: SubmitEvent) {
        event.preventDefault()
        if (password !== confirm) return
        setError('')
        try {
            await register(username, password)
            navigate('/login')
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong')
        }
    }

    return (
        <AuthLayout
            title="Create account"
            subtitle="Track clicks on your short links"
            submitLabel="Register"
            onSubmit={handleSubmit}
            footerText="Already have an account?"
            footerLinkLabel="Log in"
            footerLinkTo="/login"
        >
            <TextField
              label="Username"
              helperText="3 to 30 letters, numbers, _ or -"
              autoComplete="username"
              required
              value={username}
              onChange={(e) => setUsername(e.target.value)}
            />
            <TextField
                type="password"
                label="Password"
                autoComplete="new-password"
                required
                value={password}
                onChange={(event) => setPassword(event.target.value)}
            />
            <TextField
                type="password"
                label="Confirm password"
                autoComplete="new-password"
                required
                value={confirm}
                onChange={(event) => setConfirm(event.target.value)}
                error={mismatch}
                helperText={mismatch ? "Passwords do not match" : " "}
            />
            {error && <Alert severity="error">{error}</Alert>}
        </AuthLayout>
    )
}
