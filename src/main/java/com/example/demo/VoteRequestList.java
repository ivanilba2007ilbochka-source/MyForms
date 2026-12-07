package com.example.demo;

import java.util.List;

public record VoteRequestList
        (
                List<VoteRequest> votes
        ){
}
