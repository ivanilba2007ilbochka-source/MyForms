package com.example.demo;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
public class NominationController {

    @Autowired
    private NominationService nominationService;

    @Autowired
    private AuthService authService;

    @GetMapping("/api/nominations")
    public List<VotingNominationRecord> getNominations(){
        return nominationService.getVotingNominationRecords();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/statistics")
    public List<NominationRecord> getStatistics(){
        return nominationService.getNominationRecords();
    }

    @PostMapping("/api/votes")
    public void countVotes (@RequestBody VoteRequestList request, Authentication authentication){
    nominationService.countVotes(request, authentication.getName());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/create")
    public void createNomination (@RequestBody NominationRequest request){
        nominationService.createNomination(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/nominations/{id}")
    public void deleteNomination (@PathVariable Long id){
        nominationService.deleteNomination(id);
    }


}
