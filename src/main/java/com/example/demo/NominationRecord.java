package com.example.demo;

import java.util.List;

public record NominationRecord(
        Long id,
        String title,
        String description,
        double allVotes,
        List<NomineeRecord> nomineeList
) {
}
