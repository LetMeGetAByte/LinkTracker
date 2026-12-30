import { Container, Typography } from "@mui/material";
import { spaceIndigo } from "../theme/colors";

export default function AnalyticsPage() {
    return (
        <>
            <Container maxWidth="lg" sx={{ pt: 6 }}>
                <Typography variant="h4" component="h1" sx={{ color: spaceIndigo, fontWeight: 800 }}>
                    Analytics
                </Typography>
            </Container>
        </>
    )
}
