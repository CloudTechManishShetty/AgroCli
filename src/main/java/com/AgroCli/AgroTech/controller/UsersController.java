package com.AgroCli.AgroTech.controller;

import com.AgroCli.AgroTech.model.Users;
import com.AgroCli.AgroTech.service.UsersService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import com.AgroCli.AgroTech.dto.LoginRequest;
import com.AgroCli.AgroTech.dto.LoginResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UsersController {
    @Autowired
    private UsersService usersService;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @Autowired
    private com.AgroCli.AgroTech.security.JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Users user) {
        String result = usersService.createUser(user);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        Users user = usersService.findByPhone(loginRequest.getPhone());
        System.out.println("Login attempt for phone: " + loginRequest.getPhone());
        if (user != null) {
            System.out.println("User found: " + user.getPhone() + ", Hashed password: " + user.getPassword());
            System.out.println("Raw password: " + loginRequest.getPassword());
            boolean matches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            System.out.println("Password matches: " + matches);
            if (matches) {
                String token = jwtUtil.generateToken(user.getPhone(), user.getRole(), user.getUser_id());
                 ResponseCookie cookie = ResponseCookie.from("jwtToken", token)
                    .httpOnly(true)       // JS can't access it → safer
                    .secure(false)        // ⚠️ set true in production with HTTPS
                    .path("/")            // cookie available for all endpoints
                    .maxAge(24 * 60 * 60) // 1 day
                    .sameSite("Strict")   // adjust if frontend/backend are on different domains
                    .build();

                response.addHeader("Set-Cookie", cookie.toString());

                // ✅ Return response body with extra info
                return ResponseEntity.ok(
                    new LoginResponse(token, user.getRole(), user.getUser_id(), "Login successful")
                );
            }
        } else {
            System.out.println("No user found for phone: " + loginRequest.getPhone());
        }
        return ResponseEntity.status(401).body(new LoginResponse(null, "Invalid credentials"));
    }

    //logout api
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response, @CookieValue(name = "JwToken", required = false) String token) {
        // Clear the token cookie
        Cookie cookie = new Cookie("jwToken", null);
        cookie.setHttpOnly(true);
        // cookie.setSecure(true); // Use true if your app uses HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(0); // Set Max-Age to 0 to delete the cookie
        response.addCookie(cookie);

        return new ResponseEntity<>("Logged out successfully", HttpStatus.OK);
    }    

    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody Users user) {
        String result = usersService.createUser(user);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable("id") Long userId, @RequestBody Users user) {
        user.setUser_id(userId);
        String result = usersService.updateUser(user);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Long userId) {
        String result = usersService.deleteUser(userId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> getUser(@PathVariable("id") Long userId) {
        Users user = usersService.getUser(userId);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<Users>> getUsers(@RequestParam(value = "name", required = false) String name) {
        if (name != null) {
            return ResponseEntity.ok(usersService.getUsers(name));
        } else {
            return ResponseEntity.ok(usersService.getAllUser());
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Users> getUserByEmail(@PathVariable("email") String email) {
        Users user = usersService.findByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Users>> searchFarmers(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(name = "farmType", required = false) String farmType) {
        
        // Call the new service method
        List<Users> farmers = usersService.searchFarmers(state, district, farmType);
        
        return ResponseEntity.ok(farmers);
    }

    @GetMapping("/me")
    public ResponseEntity<Users> getMyProfile(@CookieValue(name = "jwtToken", required = false) String token) {
        
        if (token == null || token.isEmpty()) {
            // No token found, user is not logged in
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            // 1. Get the User ID from the token
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            // 2. Use your existing service to fetch the user
            Users user = usersService.getUser(userId);
            
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            return ResponseEntity.ok(user);
            
        } catch (Exception e) {
            // This handles expired or invalid tokens
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
