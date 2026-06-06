package com.readytoride.repository;

import com.readytoride.model.CUSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<CUSession, Integer> {
    Optional<CUSession> findByUuid(String uuid);
}
