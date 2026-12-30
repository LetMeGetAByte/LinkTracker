import { useState, type SubmitEvent } from "react";

import { peachGlow, spaceIndigo, slateGray, slateDark } from "../theme/colors";
import Navbar from "../components/Navbar";

import { Box, Typography, Container, TextField } from "@mui/material";
import CssBaseline from "@mui/material/CssBaseline";

export default function HomePage() {
    const [url, setUrl] = useState("")

    function handleSubmit(event: SubmitEvent) {
        event.preventDefault()
        console.log("submitted", url)
    }

    return (
        <>
            <CssBaseline/>  
            <Box sx={{ minHeight: '100vh', bgcolor: peachGlow }}>

                <Navbar />

                <Container maxWidth="md" sx={{ pt: 16, textAlign: "center" }}>
                    <Typography variant="h2" component="h1" sx={{ color: spaceIndigo, fontWeight: 800, mb: 2 }}>
                        Shorten your URL
                    </Typography>

                    <Typography sx={{ color: slateDark, mb: 5 }}>
                        Paste a long link, get a short one, and analyze it
                    </Typography>
                    
                    <Box component="form" onSubmit={handleSubmit}>
                        <TextField
                            value={url}
                            onChange={(event) => setUrl(event.target.value)}
                            fullWidth
                            type="url"
                            placeholder="https://example.com/long/link"
                            slotProps={{ htmlInput: { "aria-label": "URL to shorten" } }}
                            sx={{
                                bgcolor: "white",
                                borderRadius: 8,
                                "& fieldset": { borderColor: slateGray, borderRadius: 8 },
                                "& .Mui-focused fieldset": { borderColor: `${spaceIndigo} !important` },
                                "& input": { px: 3 },
                                "& .MuiOutlinedInput-root": { borderRadius: 8 },
                                "& input:-webkit-autofill": {
                                    WebkitBoxShadow: "0 0 0 100px white inset", // covers autofill color
                                },
                            }}
                        />
                    </Box>
                </Container>

            </Box>
        </>
    )
}