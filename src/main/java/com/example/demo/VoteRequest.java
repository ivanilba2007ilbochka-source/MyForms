package com.example.demo;

public record VoteRequest(
        Long nominationId,
        Long nomineeId
) {
}
