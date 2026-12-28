import { useState } from 'react'
import { Alert, AppBar, Button, Container, Toolbar, Typography } from '@mui/material'
import { useAuth } from '../auth/useAuth'

// Placeholder for the real LinkTracker page. Only logged-in users get here.
export function HomePage() {
  const { user, logout } = useAuth()
  const [error, setError] = useState('')

  async function handleLogout() {
    setError('')
    try {
      // On success `user` becomes null, and ProtectedRoute sends us to /login
      await logout()
    } catch {
      setError('Could not log out, please try again')
    }
  }

  return (
    <>
      <AppBar position="static">
        <Toolbar>
          {/* flexGrow: 1 fills the free space, pushing the button to the right */}
          <Typography variant="h6" component="h1" sx={{ flexGrow: 1 }}>
            LinkTracker
          </Typography>
          <Button color="inherit" onClick={handleLogout}>
            Log out
          </Button>
        </Toolbar>
      </AppBar>
      <Container sx={{ mt: 4 }}>
        {error && <Alert severity="error">{error}</Alert>}
        <Typography>Logged in as {user?.username}</Typography>
      </Container>
    </>
  )
}