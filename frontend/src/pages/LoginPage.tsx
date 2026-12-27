import { TextField } from "@mui/material";
import type { SubmitEvent } from "react";
import AuthLayout from "../layouts/AuthLayout";

export default function LoginPage() {
    function handleSubmit(event: SubmitEvent) {
        event.preventDefault()
        // TODO: call the login API once the backend has one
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
            <TextField name="email" type="email" label="Email" autoComplete="email" required />
            <TextField name="password" type="password" label="Password" autoComplete="current-password" required />
        </AuthLayout>
    )
}
