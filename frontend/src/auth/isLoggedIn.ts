// Placeholder until the backend has auth. Client-side only, not real security.
export function isLoggedIn() {
    return localStorage.getItem("loggedIn") === "true"
}
