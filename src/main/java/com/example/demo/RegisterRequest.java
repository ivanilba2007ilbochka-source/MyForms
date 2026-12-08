package com.example.demo;

public record RegisterRequest(
        String name,
        String password,
        String phoneNumber
) {
}
