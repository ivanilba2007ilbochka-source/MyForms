package com.example.demo;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
public class NominationController {

    @Autowired
    private NominationService nominationService;

    @GetMapping("/api/nominations")
    public List<NominationRecord> getNominations(){
        List<NominationRecord> records = nominationService.getNominationRecords();

        return records;
    }

    @PostMapping("/api/votes")
    public void countVotes (@RequestBody VoteRequestList request){
    nominationService.countVotes(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("api/create")
    public void createNomination (@RequestBody NominationRequest request){
        nominationService.createNomination(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/nominations/{id}")
    public void deleteNomination (@PathVariable Long id){
        nominationService.deleteNomination(id);
    }

    @PostMapping("/api/login")
    public VoterRecord login(@RequestBody LoginRequest request){
        return nominationService.logIn(request);
    }

}
