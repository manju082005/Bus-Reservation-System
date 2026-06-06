package com.readytoride.service;

import com.readytoride.exception.BusException;
import com.readytoride.exception.ReservationException;
import com.readytoride.model.*;
import com.readytoride.repository.BusRepository;
import com.readytoride.repository.BusSeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatService {

    @Autowired private BusSeatRepository seatRepo;
    @Autowired private BusRepository     busRepo;

    private static final String[] ROWS = {"A","B","C","D","E","F","G","H","I","J"};

    // ── Get full seat layout ──────────────────────────────────
    public SeatLayoutResponse getLayout(Integer busId) throws BusException {
        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new BusException("Bus not found: " + busId));

        List<BusSeat> dbSeats = seatRepo.findByBusIdOrderBySeatNumber(busId);

        // FIX: only init if NO seats exist at all for this bus
        if (dbSeats.isEmpty()) {
            dbSeats = initSeats(bus);
        }

        int cols = 2; // 2x2 layout always

        List<SeatLayoutResponse.SeatInfo> seatInfos = dbSeats.stream().map(s -> {
            String row = s.getSeatNumber().replaceAll("[0-9]", "");
            int    col = Integer.parseInt(s.getSeatNumber().replaceAll("[A-Z]", ""));
            return SeatLayoutResponse.SeatInfo.builder()
                    .seatNumber(s.getSeatNumber())
                    .status(s.getStatus().name())
                    .row(row).col(col)
                    .side(col <= cols ? "LEFT" : "RIGHT")
                    .build();
        }).collect(Collectors.toList());

        long booked = dbSeats.stream()
                .filter(s -> s.getStatus() == BusSeat.SeatStatus.BOOKED).count();

        return SeatLayoutResponse.builder()
                .busId(busId)
                .busName(bus.getBusName())
                .busType(bus.getBusType())
                .totalSeats(bus.getSeats() != null ? bus.getSeats() : dbSeats.size())
                .availableSeats((int)(dbSeats.size() - booked))
                .bookedSeats((int) booked)
                .layout("2x2")
                .seats(seatInfos)
                .build();
    }

    // ── Book specific seats ───────────────────────────────────
    @Transactional
    public List<String> bookSeats(Integer busId, List<String> seatNumbers, Integer reservationId)
            throws ReservationException, BusException {

        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new BusException("Bus not found: " + busId));

        // Ensure seats are initialised
        List<BusSeat> existing = seatRepo.findByBusIdOrderBySeatNumber(busId);
        if (existing.isEmpty()) initSeats(bus);

        List<String> booked = new ArrayList<>();
        for (String seatNum : seatNumbers) {
            String trimmed = seatNum.trim().toUpperCase();

            BusSeat seat = seatRepo.findByBusIdAndSeatNumber(busId, trimmed)
                    .orElseThrow(() -> new ReservationException(
                            "Seat " + trimmed + " not found on bus " + busId +
                            ". Valid seats: A1-J4"));

            if (seat.getStatus() == BusSeat.SeatStatus.BOOKED)
                throw new ReservationException("Seat " + trimmed + " is already booked by another user");

            seat.setStatus(BusSeat.SeatStatus.BOOKED);
            seat.setReservationId(reservationId);
            seatRepo.save(seat);
            booked.add(trimmed);
        }
        return booked;
    }

    // ── Release seats on cancellation ────────────────────────
    @Transactional
    public void releaseSeats(Integer reservationId) {
        // FIX: use direct query instead of findAll() + filter
        List<BusSeat> seats = seatRepo.findByReservationId(reservationId);
        seats.forEach(s -> {
            s.setStatus(BusSeat.SeatStatus.AVAILABLE);
            s.setReservationId(null);
        });
        if (!seats.isEmpty()) seatRepo.saveAll(seats);
    }

    // ── Init all seats for a bus (called once) ────────────────
    @Transactional
    public List<BusSeat> initSeats(Bus bus) {
        int total       = bus.getSeats() != null ? bus.getSeats() : 40;
        int totalPerRow = 4; // 2 left + 2 right

        List<BusSeat> seats = new ArrayList<>();
        int count = 0;
        for (int r = 0; r < ROWS.length && count < total; r++) {
            for (int c = 1; c <= totalPerRow && count < total; c++) {
                BusSeat seat = new BusSeat();
                seat.setBusId(bus.getBusId());
                seat.setSeatNumber(ROWS[r] + c);
                seat.setStatus(BusSeat.SeatStatus.AVAILABLE);
                seats.add(seat);
                count++;
            }
        }
        return seatRepo.saveAll(seats);
    }
}
