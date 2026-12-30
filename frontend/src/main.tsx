import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { CssBaseline } from '@mui/material'
import App from './App.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    {/* MUI's base styles: removes browser margins, sets the font and background */}
    <CssBaseline />
    <App />
  </StrictMode>,
)