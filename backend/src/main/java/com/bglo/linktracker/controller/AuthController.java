package com.bglo.linktracker.controller;

import java.util.Map;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

import com.bglo.linktracker.dto.UserDTO;
import com.bglo.linktracker.dto.request.ChangePasswordRequest;
import com.bglo.linktracker.dto.request.DeleteAccountRequest;
import com.bglo.linktracker.dto.request.RegisterRequest;
import com.bglo.linktracker.service.AuthService;

// There are no login/logout methods here: Spring Security handles those URLs
// itself (see SecurityConfig).
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SessionRegistry sessionRegistry;

    // @Valid runs the checks in RegisterRequest before this method is called
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request.username(), request.password());
    }

    // "Who am I?" React calls this on page load to see if the cookie is still
	// good. Without a valid session, Spring Security answers 401 before this runs.
    @GetMapping("/me")
    public UserDTO me(Authentication authentication) {
        return new UserDTO(authentication.getName());
    }

    // The username comes from the session, never from the request body.
    // Otherwise anyone could send someone else's username.
    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest body, Authentication authentication, HttpServletRequest request){
        authService.changePassword(authentication.getName(), body.currentPassword(), body.newPassword());

        // Log out other devices, but keep this one logged in
        expireSessions(authentication, request.getSession().getId());
    }

    // POST rather than DELETE because we send a password in the body, and
    // bodies on DELETE requests aren't reliably supported
    // If DELETE is used it could cause the database to break and cause errors since we are sending something in the body
    @PostMapping("/delete-account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@Valid @RequestBody DeleteAccountRequest body, Authentication authentication, HttpServletRequest request, HttpServletResponse response){
        authService.deleteAccount(authentication.getName(), body.password());

        // Deleting the row doesn't end sessions. If one survived and someone
        // re-registered this username, it would be logged in to THEIR account.
        expireSessions(authentication, null);
        new SecurityContextLogoutHandler().logout(request, response, authentication);
    } 

    // Ends all of this user's sessions except keepSessionId (null = end all)
    private void expireSessions(Authentication authentication, String keepSessionId){
        for(SessionInformation session : sessionRegistry.getAllSessions(authentication.getPrincipal(), false)){
            if(!session.getSessionId().equals(keepSessionId)){
                session.expireNow();
            }
        }
    }


    // --- Turn exceptions into { "message": "..." } for the frontend ---

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalid(MethodArgumentNotValidException e) {
        return Map.of("message", e.getBindingResult().getAllErrors().getFirst().getDefaultMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException e) {
        return Map.of("message", e.getMessage());
    }

    @ExceptionHandler(AuthService.UsernameTakenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> usernameTaken() {
        return Map.of("message", "That username is already taken");
    }
}
