import { useState, type SubmitEvent } from "react";
import {
    Alert, Button, Container, Dialog, DialogActions, DialogContent,
    DialogContentText, DialogTitle, Paper, Stack, TextField, Typography,
} from "@mui/material";

import { changePassword } from "../auth/api";
import { useAuth } from "../auth/useAuth";
import { slateDark, spaceIndigo } from "../theme/colors";

// The page is just a layout. Each section below manages its own state, so
// typing in one form doesn't affect the other.
export default function ManageAccountPage() {
    const { user } = useAuth()

    return (
        <Container maxWidth="sm" sx={{ py: 6 }}>
            <Typography variant="h4" component="h1" sx={{ color: spaceIndigo, fontWeight: 800 }}>
                Manage account
            </Typography>
            <Typography sx={{ color: slateDark, mb: 4 }}>
                Logged in as <strong>{user?.username}</strong>
            </Typography>

            <Stack spacing={3}>
                <ChangePasswordSection />
                <DeleteAccountSection />
            </Stack>
        </Container>
    )
}

function ChangePasswordSection() {
    const [current, setCurrent] = useState("")
    const [next, setNext] = useState("")
    const [confirm, setConfirm] = useState("")
    const [error, setError] = useState("")
    const [success, setSuccess] = useState(false)
    const [saving, setSaving] = useState(false)

    // Calculated on every render, so it doesn't need its own state
    const mismatch = confirm !== "" && next !== confirm

    async function handleSubmit(event: SubmitEvent) {
        event.preventDefault() // stop the browser from reloading the page
        if (next !== confirm) return

        setError("")
        setSuccess(false)
        setSaving(true)
        try {
            await changePassword(current, next)
            setSuccess(true)
            // Don't leave passwords sitting in the form
            setCurrent("")
            setNext("")
            setConfirm("")
        } catch (err) {
            setError(err instanceof Error ? err.message : "Something went wrong")
        } finally {
            setSaving(false) // runs whether it worked or failed
        }
    }

    return (
        <Paper elevation={0} sx={{ p: 4, borderRadius: 4 }}>
            <Typography variant="h6" component="h2" sx={{ color: spaceIndigo, fontWeight: 700, mb: 2 }}>
                Change password
            </Typography>

            <Stack component="form" onSubmit={handleSubmit} spacing={2}>
                <TextField
                    label="Current password"
                    type="password"
                    autoComplete="current-password"
                    required
                    value={current}
                    onChange={(e) => setCurrent(e.target.value)}
                />
                <TextField
                    label="New password"
                    type="password"
                    autoComplete="new-password"
                    required
                    helperText="8 to 72 characters"
                    value={next}
                    onChange={(e) => setNext(e.target.value)}
                />
                <TextField
                    label="Confirm new password"
                    type="password"
                    autoComplete="new-password"
                    required
                    value={confirm}
                    onChange={(e) => setConfirm(e.target.value)}
                    error={mismatch}
                    helperText={mismatch ? "Passwords do not match" : " "}
                />

                {error && <Alert severity="error">{error}</Alert>}
                {success && (
                    <Alert severity="success">Password changed. Your other devices were logged out.</Alert>
                )}

                <Button
                    type="submit"
                    variant="contained"
                    disableElevation
                    disabled={saving} // prevents double submits
                    sx={{ textTransform: "none", borderRadius: 5, bgcolor: spaceIndigo }}
                >
                    {saving ? "Saving..." : "Change password"}
                </Button>
            </Stack>
        </Paper>
    )
}

function DeleteAccountSection() {
    const { deleteAccount } = useAuth()
    const [open, setOpen] = useState(false)
    const [password, setPassword] = useState("")
    const [error, setError] = useState("")
    const [deleting, setDeleting] = useState(false)

    function handleClose() {
        if (deleting) return // too late to cancel
        setOpen(false)
        setPassword("")
        setError("")
    }

    async function handleSubmit(event: SubmitEvent) {
        event.preventDefault()
        setError("")
        setDeleting(true)
        try {
            // On success `user` becomes null, and ProtectedRoute redirects
            // us to /login, so there is nothing else to do here
            await deleteAccount(password)
        } catch (err) {
            setError(err instanceof Error ? err.message : "Something went wrong")
            setDeleting(false)
        }
    }

    return (
        <Paper elevation={0} sx={{ p: 4, borderRadius: 4 }}>
            <Typography variant="h6" component="h2" sx={{ color: spaceIndigo, fontWeight: 700, mb: 1 }}>
                Delete account
            </Typography>
            <Typography sx={{ color: slateDark, mb: 2 }}>
                This permanently deletes your account. It can't be undone.
            </Typography>
            <Button
                variant="outlined"
                color="error"
                onClick={() => setOpen(true)}
                sx={{ textTransform: "none", borderRadius: 5 }}
            >
                Delete account
            </Button>

            {/* The first button only opens this dialog. Nothing is deleted
                until the password is entered and the form is submitted. */}
            <Dialog open={open} onClose={handleClose} aria-labelledby="delete-account-title">
                <form onSubmit={handleSubmit}>
                    <DialogTitle id="delete-account-title">Delete your account?</DialogTitle>
                    <DialogContent>
                        <DialogContentText sx={{ mb: 2 }}>
                            Enter your password to confirm.
                        </DialogContentText>
                        <TextField
                            label="Password"
                            type="password"
                            autoComplete="current-password"
                            required
                            fullWidth
                            margin="dense"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                        />
                        {error && <Alert severity="error" sx={{ mt: 1 }}>{error}</Alert>}
                    </DialogContent>
                    <DialogActions>
                        {/* type="button" so Cancel doesn't submit the form */}
                        <Button type="button" onClick={handleClose} disabled={deleting}>Cancel</Button>
                        <Button type="submit" color="error" disabled={deleting}>
                            {deleting ? "Deleting..." : "Delete account"}
                        </Button>
                    </DialogActions>
                </form>
            </Dialog>
        </Paper>
    )
}