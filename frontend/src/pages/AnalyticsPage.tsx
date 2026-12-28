import { Box, Container, Typography } from "@mui/material";
import CssBaseline from "@mui/material/CssBaseline";
import Navbar from "../components/Navbar";
import { peachGlow, spaceIndigo } from "../theme/colors";

export default function AnalyticsPage() {
    return (
        <>
            <CssBaseline />
            <Box sx={{ minHeight: "100vh", bgcolor: peachGlow }}>
                <Navbar />
                <Container maxWidth="lg" sx={{ pt: 6 }}>
                    <Typography variant="h4" component="h1" sx={{ color: spaceIndigo, fontWeight: 800 }}>
                        Analytics
                    </Typography>
                </Container>
            </Box>
        </>
    )
}
