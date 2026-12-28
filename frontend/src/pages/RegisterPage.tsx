import { useState, type FormEvent } from 'react'
import { Link as RouterLink, useNavigate } from 'react-router'
import { Alert, Button, Container, Link, Stack, TextField, Typography } from '@mui/material'
import { register } from '../auth/api'

export function RegisterPage() {
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  async function handleSubmit(e: FormEvent) {
    e.preventDefault() // stop the browser from reloading the page
    setError('')
    try {
      await register(username, password)
      navigate('/login')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong')
    }
  }

  return (
    // Container centers the page. Stack puts even spacing between its children,
    // and component="form" makes it render a real <form> element.
    // In sx, numbers are multiples of 8px, so mt: 8 is a 64px top margin.
    <Container maxWidth="xs" sx={{ mt: 8 }}>
      <Stack component="form" spacing={2} onSubmit={handleSubmit}>
        <Typography variant="h4" component="h1">
          Register
        </Typography>
        <TextField
          label="Username"
          helperText="3 to 30 letters, numbers, _ or -"
          autoComplete="username"
          required
          value={username}
          onChange={(e) => setUsername(e.target.value)}
        />
        {/* slotProps.htmlInput passes attributes to the real <input> inside.
            minLength is for quick feedback. The backend check is the real one,
            because anyone can skip the browser and call the API directly. */}
        <TextField
          label="Password"
          type="password"
          helperText="At least 8 characters"
          autoComplete="new-password"
          required
          slotProps={{ htmlInput: { minLength: 8, maxLength: 72 } }}
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
        {error && <Alert severity="error">{error}</Alert>}
        <Button type="submit" variant="contained">
          Create account
        </Button>
        {/* MUI's look with React Router's navigation (no page reload) */}
        <Typography>
          Already registered?{' '}
          <Link component={RouterLink} to="/login">
            Log in
          </Link>
        </Typography>
      </Stack>
    </Container>
  )
}