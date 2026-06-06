package com.readytoride.repository;

import com.readytoride.model.BusSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusSeatRepository extends JpaRepository<BusSeat, Integer> {

    List<BusSeat> findByBusIdOrderBySeatNumber(Integer busId);

    Optional<BusSeat> findByBusIdAndSeatNumber(Integer busId, String seatNumber);

    List<BusSeat> findByBusIdAndStatus(Integer busId, BusSeat.SeatStatus status);

    // FIX: direct query instead of findAll() + filter
    List<BusSeat> findByReservationId(Integer reservationId);

    long countByBusIdAndStatus(Integer busId, BusSeat.SeatStatus status);

    @Modifying
    @Transactional
    @Query("DELETE FROM BusSeat s WHERE s.busId = :busId")
    void deleteByBusId(Integer busId);
}
