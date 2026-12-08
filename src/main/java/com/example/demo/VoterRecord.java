package com.example.demo;

public record VoterRecord(
        Long id,
        String name,
        String phoneNumber,
        String role,
        boolean voted
) {
}
