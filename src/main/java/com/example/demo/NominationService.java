package com.example.demo;


import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;



@Service
public class NominationService {

    @Autowired
    private NominationRepository nominationRepository;

    @Autowired
    private VoterRepository voterRepository;

    @Transactional
    public List<NominationRecord> getNominationRecords(){
        List<Nomination> nominations = nominationRepository.findAllByOrderByIdAsc();

        if (nominations.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "We couldnt manage to find nominations");
        }
        List<NominationRecord> records = new ArrayList<>();

        for (Nomination nomination : nominations){
            NominationRecord record = new NominationRecord(
                    nomination.getId(),
                    nomination.getTitle(),
                    nomination.getDescription(),
                    nomination.getVotes(),
                    nomination.getNominees().stream().map(
                            nominee -> new NomineeRecord(nominee.getId(), nominee.getName()))
                                    .toList()
            );

            records.add(record);
        }

        return records;
    }

    public VoterRecord logIn(LoginRequest request){

        Voter voter = voterRepository.findByName(request.name())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "We didnt find"));

        if (request.password() == null || !request.password().equals(voter.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong password or login");
        }

        return new VoterRecord(voter.getId(), voter.getName(), voter.getPhoneNumber(), voter.getRole().toString());

    }

    @Transactional
    public void countVotes (VoteRequestList votes){

        List<VoteRequest> requestVotes = votes.votes();

        for (VoteRequest requestVote : requestVotes){
            Nomination nomination = nominationRepository.findById(requestVote.nominationId())
                    .orElseThrow(() ->  new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "We couldnt manage to find nomination by this ID"
                    ));
            Nominee nominee = nomination.getNominees().stream()
                    .filter(n -> requestVote.nomineeId().equals(n.getId()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Nominee does not belong to this nomination"
                    ));

            nominee.setCount(nominee.getCount() + 1);


        }
        percentageCount();
    }

    @Transactional
    public void percentageCount(){
        List<Nomination> nominations = nominationRepository.findAllByOrderByIdAsc();

        for (Nomination nomination : nominations){
            List<Nominee> nominees = nomination.getNominees();
            double allVotes = nominees.stream().mapToInt(Nominee::getCount).sum();
            nomination.setVotes(allVotes);
            for (Nominee nominee : nominees){
                if (allVotes != 0){
                    double votePercentage = (nominee.getCount() / allVotes) * 100;
                    nominee.setNominationPercentage(votePercentage);
                }
                else{
                    nominee.setNominationPercentage(0);
                }
            }

        }
    }

    @Transactional
    public void createNomination(NominationRequest request){
        if (request == null ||
                request.title() == null ||
                request.title().trim().isEmpty() ||
                request.nomineeRecordList() == null ||
                request.nomineeRecordList().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "We cant add nomination without title or nominees");
        }

        Nomination nomination = new Nomination(
                request.title(),
                request.description(),
                List.of()
        );

        List<Nominee> nominees = new ArrayList<>();

        for (NomineeRecord record : request.nomineeRecordList()){
            if (record == null || record.name() == null || record.name().trim().isEmpty()){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "We cant add nominee without name");
            }

            Nominee nominee = new Nominee(
                    record.name(),
                    nomination
            );

            nominees.add(nominee);
        }

        nomination.setNominees(nominees);

        nominationRepository.save(nomination);
    }

    @Transactional
    public void deleteNomination(Long id){

        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nomination id is required");
        }

        Nomination nomination = nominationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "We didnt find nomination by this id"
                ));

        nominationRepository.delete(nomination);

    }

}
