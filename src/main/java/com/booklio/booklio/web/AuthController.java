package com.booklio.booklio.web;

import com.booklio.booklio.domain.User;
import com.booklio.booklio.service.AuthService;
import com.booklio.booklio.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(final AuthService authService, final UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user){
        try{
            User registeredUser = userService.registerUser(user);
            String token = authService.login(user.getUsername(), user.getPassword());

            return ResponseEntity.ok(Map.of(
                    "message", "User registered successfully","user",registeredUser,
                    "token", token
            ));
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> credentials){
        try{
            String username = credentials.get("username");
            String password = credentials.get("password");

            String token = authService.login(username, password);

            return ResponseEntity.ok(Map.of("message",
                    "Login successful!","token",token,
            "user",userService.findByUsername(username).orElseThrow()));
        }catch(RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(){
        authService.logout();
        return ResponseEntity.ok(Map.of("message", "Logout successful!"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(){
        User user = authService.getCurrentUser();
        if(user == null){
            return ResponseEntity.status(401).body(Map.of("message", "You are not logged in!"));
        }
        return ResponseEntity.ok(Map.of("user", user));
    }

}
