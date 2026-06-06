package com.readytoride.service;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.model.*;
import com.readytoride.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired private BusRepository         busRepo;
    @Autowired private UserRepository        userRepo;
    @Autowired private ReservationRepository reservationRepo;
    @Autowired private RouteRepository       routeRepo;
    @Autowired private AuthService           authService;

    // Optional — may not exist yet
    @Autowired(required = false)
    private BusSeatRepository seatRepo;

    // ── Dashboard ─────────────────────────────────────────────
    public AdminDashboard getDashboard(String token) throws LoginException {
        authService.requireAdmin(token);

        long totalBuses    = busRepo.count();
        long totalUsers    = userRepo.count();
        List<Reservation> allRes = reservationRepo.findAll();
        long totalBookings = allRes.size();
        long confirmed     = allRes.stream()
            .filter(r -> "Confirmed".equalsIgnoreCase(r.getReservationStatus())).count();
        long cancelled     = allRes.stream()
            .filter(r -> "Cancelled".equalsIgnoreCase(r.getReservationStatus())).count();

        double revenue = allRes.stream()
            .filter(r -> "Confirmed".equalsIgnoreCase(r.getReservationStatus()))
            .mapToDouble(r -> r.getTotalPrice() != null ? r.getTotalPrice() : 0)
            .sum();

        // Seat counts from bus table (safe fallback)
        long totalSeats     = busRepo.findAll().stream()
            .mapToLong(b -> b.getSeats() != null ? b.getSeats() : 0).sum();
        long bookedSeats    = busRepo.findAll().stream()
            .mapToLong(b -> {
                int seats = b.getSeats() != null ? b.getSeats() : 0;
                int avail = b.getAvailableSeats() != null ? b.getAvailableSeats() : seats;
                return seats - avail;
            }).sum();
        long availableSeats = totalSeats - bookedSeats;

        // Recent bookings — build passenger name from user table
        Map<Integer, String> reservationToUser = new HashMap<>();
        userRepo.findAll().forEach(u -> {
            if (u.getReservation() != null && u.getReservation().getReservationId() != null) {
                String fullName = (u.getFirstName() != null ? u.getFirstName() : "") +
                    (u.getLastName() != null ? " " + u.getLastName() : "");
                reservationToUser.put(u.getReservation().getReservationId(), fullName.trim());
            }
        });

        List<AdminDashboard.RecentBooking> recent = allRes.stream()
            .sorted(Comparator.comparingInt(
                r -> r.getReservationId() != null ? -r.getReservationId() : 0))
            .limit(10)
            .map(r -> AdminDashboard.RecentBooking.builder()
                .reservationId(r.getReservationId())
                .passengerName(reservationToUser.getOrDefault(r.getReservationId(), "Guest"))
                .busName(r.getBus() != null ? r.getBus().getBusName() : "N/A")
                .from(r.getSource())
                .to(r.getDestination())
                .date(r.getReservationDate() != null ? r.getReservationDate().toString() : "")
                .status(r.getReservationStatus())
                .amount(r.getTotalPrice())
                .build())
            .collect(Collectors.toList());

        return AdminDashboard.builder()
            .totalBuses(totalBuses).totalUsers(totalUsers)
            .totalBookings(totalBookings).confirmedBookings(confirmed)
            .cancelledBookings(cancelled).bookedSeats(bookedSeats)
            .availableSeats(availableSeats).totalRevenue(revenue)
            .recentBookings(recent).build();
    }

    // ── Buses ─────────────────────────────────────────────────
    public List<Bus> getAllBuses(String token) throws LoginException {
        authService.requireAdmin(token);
        return busRepo.findAll();
    }

    public Bus addBus(Bus bus, String token) throws LoginException {
        authService.requireAdmin(token);
        bus.setAvailableSeats(bus.getSeats());
        Bus saved = busRepo.save(bus);
        // Auto-create route if missing
        if (bus.getRouteFrom() != null && bus.getRouteTo() != null) {
            routeRepo.findByRouteFromIgnoreCaseAndRouteToIgnoreCase(
                bus.getRouteFrom(), bus.getRouteTo()).orElseGet(() -> {
                Route r = new Route();
                r.setRouteFrom(bus.getRouteFrom());
                r.setRouteTo(bus.getRouteTo());
                r.setDistance(0);
                r.setBuslist(new ArrayList<>());
                return routeRepo.save(r);
            });
        }
        return saved;
    }

    public Bus updateBus(Integer busId, Bus bus, String token) throws LoginException, BusException {
        authService.requireAdmin(token);
        Bus ex = busRepo.findById(busId)
            .orElseThrow(() -> new BusException("Bus not found: " + busId));
        if (bus.getBusName()       != null) ex.setBusName(bus.getBusName());
        if (bus.getDriverName()    != null) ex.setDriverName(bus.getDriverName());
        if (bus.getBusType()       != null) ex.setBusType(bus.getBusType());
        if (bus.getRouteFrom()     != null) ex.setRouteFrom(bus.getRouteFrom());
        if (bus.getRouteTo()       != null) ex.setRouteTo(bus.getRouteTo());
        if (bus.getDepartureTime() != null) ex.setDepartureTime(bus.getDepartureTime());
        if (bus.getArrivalTime()   != null) ex.setArrivalTime(bus.getArrivalTime());
        if (bus.getSeats()         != null) ex.setSeats(bus.getSeats());
        if (bus.getPrice()         != null) ex.setPrice(bus.getPrice());
        return busRepo.save(ex);
    }

    @Transactional
    public void deleteBus(Integer busId, String token) throws LoginException, BusException {
        authService.requireAdmin(token);
        Bus bus = busRepo.findById(busId)
            .orElseThrow(() -> new BusException("Bus not found: " + busId));
        if (seatRepo != null) seatRepo.deleteByBusId(busId);
        busRepo.delete(bus);
    }

    // ── Bookings ──────────────────────────────────────────────
    public List<Reservation> getAllBookings(String token) throws LoginException {
        authService.requireAdmin(token);
        return reservationRepo.findAll();
    }

    // ── Seats ─────────────────────────────────────────────────
    public SeatLayoutResponse getSeats(Integer busId, String token) throws LoginException, BusException {
        authService.requireAdmin(token);
        Bus bus = busRepo.findById(busId)
            .orElseThrow(() -> new BusException("Bus not found: " + busId));

        int total = bus.getSeats() != null ? bus.getSeats() : 40;
        int avail = bus.getAvailableSeats() != null ? bus.getAvailableSeats() : total;
        int booked = total - avail;

        // Generate seat layout from bus data (no DB seat table needed)
        String[] ROWS = {"A","B","C","D","E","F","G","H","I","J"};
        List<SeatLayoutResponse.SeatInfo> seats = new ArrayList<>();
        int count = 0;
        for (String row : ROWS) {
            for (int c = 1; c <= 4 && count < total; c++) {
                boolean isBooked = count >= avail; // last N seats are booked
                seats.add(SeatLayoutResponse.SeatInfo.builder()
                    .seatNumber(row + c)
                    .status(isBooked ? "BOOKED" : "AVAILABLE")
                    .row(row).col(c)
                    .side(c <= 2 ? "LEFT" : "RIGHT")
                    .build());
                count++;
            }
        }

        // If seat repo exists, use real data
        if (seatRepo != null) {
            List<BusSeat> dbSeats = seatRepo.findByBusIdOrderBySeatNumber(busId);
            if (!dbSeats.isEmpty()) {
                seats = dbSeats.stream().map(s -> {
                    String row = s.getSeatNumber().replaceAll("[0-9]", "");
                    int col    = Integer.parseInt(s.getSeatNumber().replaceAll("[A-Z]", ""));
                    return SeatLayoutResponse.SeatInfo.builder()
                        .seatNumber(s.getSeatNumber()).status(s.getStatus().name())
                        .row(row).col(col).side(col <= 2 ? "LEFT" : "RIGHT").build();
                }).collect(Collectors.toList());
                booked = (int) dbSeats.stream()
                    .filter(s -> s.getStatus() == BusSeat.SeatStatus.BOOKED).count();
                avail  = total - booked;
            }
        }

        return SeatLayoutResponse.builder()
            .busId(busId).busName(bus.getBusName()).busType(bus.getBusType())
            .totalSeats(total).availableSeats(avail).bookedSeats(booked)
            .layout("2x2").seats(seats).build();
    }

    public Object toggleSeat(Integer busId, String seatNumber, String token)
            throws LoginException, BusException {
        authService.requireAdmin(token);
        if (seatRepo == null)
            throw new BusException("Seat management table not initialized. Run seats_table.sql first.");
        Bus bus = busRepo.findById(busId)
            .orElseThrow(() -> new BusException("Bus not found: " + busId));
        BusSeat seat = seatRepo.findByBusIdAndSeatNumber(busId, seatNumber)
            .orElseGet(() -> {
                BusSeat s = new BusSeat();
                s.setBusId(busId); s.setSeatNumber(seatNumber);
                s.setStatus(BusSeat.SeatStatus.AVAILABLE);
                return s;
            });
        seat.setStatus(seat.getStatus() == BusSeat.SeatStatus.AVAILABLE
            ? BusSeat.SeatStatus.BOOKED : BusSeat.SeatStatus.AVAILABLE);
        // Update bus available seats count
        if (seat.getStatus() == BusSeat.SeatStatus.BOOKED) {
            bus.setAvailableSeats(Math.max(0, (bus.getAvailableSeats() != null ? bus.getAvailableSeats() : 0) - 1));
        } else {
            bus.setAvailableSeats((bus.getAvailableSeats() != null ? bus.getAvailableSeats() : 0) + 1);
        }
        busRepo.save(bus);
        return seatRepo.save(seat);
    }
}
