import { AppBar, Toolbar, Typography, Button } from "@mui/material";
import { Link } from "react-router";
import { peachGlow, spaceIndigo, peachDark } from "../theme/colors";

export default function Navbar() {
    return (
        // AppBar positions a box at the top of the page
        // ToolBar manages the spacing an positioning of elements inside the AppBar
        <AppBar position="static" elevation={0} sx={{ bgcolor: spaceIndigo }}>
            <Toolbar sx={{ px: { xs: 2, md: 6 }, minHeight: 72 }}>
                <Typography variant="h6" sx={{ flexGrow: 1, fontWeight: 700 }}>
                    <Link to="/" style={{ color: peachGlow, textDecoration: "none" }}>
                        LinkTracker
                    </Link>
                </Typography>

                <Button component={Link} to="/analytics" sx={{ textTransform: "none", mr: 1, color: "white" }}>
                    Analytics
                </Button>

                <Button component={Link} to="/login" sx={{ textTransform: "none", mr: 1, color: "white" }}>
                    Login
                </Button>
                
                <Button
                    component={Link}
                    to="/register"
                    variant="contained"
                    disableElevation
                    sx={{ textTransform: "none", borderRadius: 5, px: 3, bgcolor: peachGlow, color: spaceIndigo, "&:hover": { bgcolor: peachDark } }}
                >
                    Register
                </Button>
            </Toolbar>
        </AppBar>
    )
}
