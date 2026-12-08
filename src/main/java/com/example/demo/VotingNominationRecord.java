package com.example.demo;

import java.util.List;

public record VotingNominationRecord(
        Long id,
        String title,
        String description,
        List<VotingNomineeRecord> nomineeList
) {
}
