package com.example.demo;

import java.util.List;

public record NominationRequest(
        Long id,
        String title,
        String description,
        List<NomineeRecord> nomineeRecordList
) {
}
