package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AuthService {

    private final VoterRepository voterRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(VoterRepository voterRepository, PasswordEncoder passwordEncoder) {
        this.voterRepository = voterRepository;
        this.passwordEncoder = passwordEncoder;
    }



    public VoterRecord logIn(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse){

        Voter voter = voterRepository.findByName(request.name())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Wrong login or password"));

        if(!passwordEncoder.matches(request.password(), voter.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Wrong login or password");
        }

        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        List<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority(voter.getRole().name()));

        Authentication authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        voter.getName(),
                        null,
                        authorities
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository()
                .saveContext(context, httpRequest, httpResponse);



        return new VoterRecord(
                voter.getId(),
                voter.getName(),
                voter.getPhoneNumber(),
                voter.getRole().toString(),
                voter.getIsVoted()
        );

    }

    public VoterRecord currentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        String name = authentication.getName();
        Voter voter = voterRepository.findByName(name)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return new VoterRecord(
                voter.getId(),
                voter.getName(),
                voter.getPhoneNumber(),
                voter.getRole().toString(),
                voter.getIsVoted()
        );
    }

    @Transactional
    public VoterRecord register(RegisterRequest request){

        if (request.name() == null ||
                request.name().isEmpty() ||
                request.password() == null ||
                request.password().isEmpty() ||
                request.phoneNumber() == null ||
                request.phoneNumber().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You need to fill all strokes");
        }

        Voter voter = new Voter();

        voter.setName(request.name());
        voter.setPassword(passwordEncoder.encode(request.password()));
        voter.setPhoneNumber(request.phoneNumber());

        voterRepository.save(voter);

        return new VoterRecord(
                voter.getId(),
                voter.getName(),
                voter.getPhoneNumber(),
                voter.getRole().toString(),
                voter.getIsVoted()
        );

    }


}
