package com.booklio.booklio.web;

import com.booklio.booklio.domain.User;
import com.booklio.booklio.service.AuthService;
import com.booklio.booklio.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<?> getAllUsers(){
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable UUID id){
        return userService.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(){
        User currentUser = authService.getCurrentUser();
        if(currentUser == null){
            return ResponseEntity.status(401).body(Map.of("error","Not authenticated!"));
        }
        return ResponseEntity.ok(currentUser);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody User userDetails){
        try{
            User currentUser = authService.getCurrentUser();
            if(currentUser == null){
                return ResponseEntity.status(401).body(Map.of("error","Not authenticated!"));
            }
            User updatedUser = userService.updateUser(currentUser.getId(), userDetails);
            return ResponseEntity.ok(updatedUser);
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }

    @PutMapping("/{id}/add-funds")
    public ResponseEntity<?> addFunds(@PathVariable UUID id,@RequestBody Map<String, Integer> request){
        try{
            Integer amount = request.get("amount");
            userService.addFunds(id, amount);
            return ResponseEntity.ok().body(Map.of("message","Funds added successfully!",
                    "new balance",userService.getUserBalance(id)));
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<?> getBalance(@PathVariable UUID id){
        try{
            Integer balance = userService.getUserBalance(id);
            return ResponseEntity.ok(Map.of("balance",balance));
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable UUID id){
        try{
            userService.deleteUser(id);
            return ResponseEntity.ok().body(Map.of("message","User deleted successfully!"));
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }
}
