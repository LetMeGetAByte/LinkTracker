import { TextField } from "@mui/material";
import { useState, type SubmitEvent } from "react";
import AuthLayout from "../layouts/AuthLayout";

export default function RegisterPage() {
    const [password, setPassword] = useState("")
    const [confirm, setConfirm] = useState("")
    const mismatch = confirm !== "" && password !== confirm

    function handleSubmit(event: SubmitEvent) {
        event.preventDefault()
        if (password !== confirm) return
        // TODO: call the register API once the backend has one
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
            <TextField name="email" type="email" label="Email" autoComplete="email" required />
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
        </AuthLayout>
    )
}
