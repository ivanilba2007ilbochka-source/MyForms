package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NominationRepository extends JpaRepository<Nomination, Long> {
    List<Nomination> findAllByOrderByIdAsc();

    Optional<Nomination> findById(Long id);
}
