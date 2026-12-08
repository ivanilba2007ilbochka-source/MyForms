package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/api/login")
    public VoterRecord login(@RequestBody LoginRequest request,
                             HttpServletRequest httpRequest,
                             HttpServletResponse httpResponse){
        return authService.logIn(request,httpRequest, httpResponse);
    }

    @GetMapping("/api/me")
    public VoterRecord currentUser(){
        return authService.currentUser();
    }

    @PostMapping("/api/register")
    public VoterRecord register (@RequestBody RegisterRequest request){
        return authService.register(request);
    }
}
