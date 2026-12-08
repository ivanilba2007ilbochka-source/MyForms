package com.example.demo;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VoterRepository extends JpaRepository<Voter, Long> {

    Optional<Voter> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select voter from Voter voter where voter.name = :name")
    Optional<Voter> findByNameForUpdate(@Param("name") String name);
}
