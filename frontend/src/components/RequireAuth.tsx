import type { ReactNode } from "react";
import { Navigate } from "react-router";
import { isLoggedIn } from "../auth/isLoggedIn";

export default function RequireAuth({ children }: { children: ReactNode }) {
    return isLoggedIn() ? children : <Navigate to="/login" replace />
}
