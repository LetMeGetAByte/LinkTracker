import { Box, Container, Paper, Typography, Stack, Button } from "@mui/material";
import CssBaseline from "@mui/material/CssBaseline";
import type { ReactNode, SubmitEvent } from "react";
import { Link } from "react-router";
import Navbar from "../components/Navbar";
import { peachGlow, spaceIndigo, slateDark } from "../theme/colors";

type Props = {
    title: string
    subtitle: string
    submitLabel: string
    onSubmit: (event: SubmitEvent) => void
    footerText: string
    footerLinkLabel: string
    footerLinkTo: string
    children: ReactNode
}

export default function AuthLayout(props: Props) {
    return (
        <>
            <CssBaseline />
            <Box sx={{ minHeight: "100vh", bgcolor: peachGlow }}>
                <Navbar />
                <Container maxWidth="xs" sx={{ py: 10 }}>
                    <Paper elevation={0} sx={{ p: 4, borderRadius: 4, textAlign: "center" }}>
                        <Typography variant="h4" component="h1" sx={{ color: spaceIndigo, fontWeight: 800, mb: 1 }}>
                            {props.title}
                        </Typography>
                        <Typography sx={{ color: slateDark, mb: 4 }}>{props.subtitle}</Typography>

                        <Stack component="form" onSubmit={props.onSubmit} spacing={2}>
                            {props.children}
                            <Button
                                type="submit"
                                variant="contained"
                                size="large"
                                disableElevation
                                sx={{ textTransform: "none", borderRadius: 5, bgcolor: spaceIndigo }}
                            >
                                {props.submitLabel}
                            </Button>
                        </Stack>

                        <Typography variant="body2" sx={{ color: slateDark, mt: 3 }}>
                            {props.footerText}{" "}
                            <Link to={props.footerLinkTo} style={{ color: spaceIndigo, fontWeight: 700 }}>
                                {props.footerLinkLabel}
                            </Link>
                        </Typography>
                    </Paper>
                </Container>
            </Box>
        </>
    )
}
