package com.readytoride.service;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.model.Bus;
import com.readytoride.model.Route;
import com.readytoride.repository.BusRepository;
import com.readytoride.repository.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusService {

    @Autowired private BusRepository busRepo;
    @Autowired private RouteRepository routeRepo;
    @Autowired private AuthService authService;

    public Bus addBus(Bus bus, String token) throws BusException, LoginException {
        authService.requireAdmin(token);
        Route route = routeRepo.findByRouteFromIgnoreCaseAndRouteToIgnoreCase(bus.getRouteFrom(), bus.getRouteTo())
                .orElseThrow(() -> new BusException(
                        "No route found for: " + bus.getRouteFrom() + " → " + bus.getRouteTo()));
        bus.setRoute(route);
        bus.setAvailableSeats(bus.getSeats());
        Bus saved = busRepo.save(bus);
        route.getBuslist().add(saved);
        return saved;
    }

    public Bus updateBus(Bus bus, String token) throws BusException, LoginException {
        authService.requireAdmin(token);
        Bus existing = busRepo.findById(bus.getBusId())
                .orElseThrow(() -> new BusException("Bus not found with id: " + bus.getBusId()));

        if (bus.getBusName()       != null) existing.setBusName(bus.getBusName());
        if (bus.getDriverName()    != null) existing.setDriverName(bus.getDriverName());
        if (bus.getBusType()       != null) existing.setBusType(bus.getBusType());
        if (bus.getArrivalTime()   != null) existing.setArrivalTime(bus.getArrivalTime());
        if (bus.getDepartureTime() != null) existing.setDepartureTime(bus.getDepartureTime());
        if (bus.getSeats()         != null) existing.setSeats(bus.getSeats());
        if (bus.getAvailableSeats()!= null) existing.setAvailableSeats(bus.getAvailableSeats());

        if (bus.getRouteFrom() != null && bus.getRouteTo() != null) {
            Route route = routeRepo.findByRouteFromIgnoreCaseAndRouteToIgnoreCase(bus.getRouteFrom(), bus.getRouteTo())
                    .orElseThrow(() -> new BusException("Route not found for given source/destination"));
            existing.setRouteFrom(bus.getRouteFrom());
            existing.setRouteTo(bus.getRouteTo());
            existing.setRoute(route);
        }

        return busRepo.save(existing);
    }

    public Bus deleteBus(Integer busId, String token) throws BusException, LoginException {
        authService.requireAdmin(token);
        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new BusException("Bus not found with id: " + busId));

        if (!bus.getAvailableSeats().equals(bus.getSeats()))
            throw new BusException("Cannot delete bus — it has active bookings");

        busRepo.delete(bus);
        return bus;
    }

    public Bus getBus(Integer busId, String token) throws BusException, LoginException {
        authService.resolveSession(token);
        return busRepo.findById(busId)
                .orElseThrow(() -> new BusException("Bus not found with id: " + busId));
    }

    public List<Bus> searchBuses(String from, String to, String token) throws BusException, LoginException {
        authService.resolveSession(token);
        List<Bus> buses = busRepo.findByRouteFromIgnoreCaseAndRouteToIgnoreCase(from, to);
        if (buses.isEmpty())
            throw new BusException("No buses available from " + from + " to " + to);
        return buses;
    }

    /**
     * Date-aware search:
     * - For TODAY: exclude buses that have already departed
     * - For FUTURE dates: return all buses on that route (they run daily)
     * - Always exclude fully booked buses
     */
    public List<Bus> searchBusesByDate(String from, String to, String date, String token)
            throws BusException, LoginException {
        authService.resolveSession(token);

        List<Bus> buses = busRepo.findByRouteFromIgnoreCaseAndRouteToIgnoreCase(from, to);
        if (buses.isEmpty())
            throw new BusException("No buses available from " + from + " to " + to);

        java.time.LocalDate today    = java.time.LocalDate.now();
        java.time.LocalDate travelDate = null;

        if (date != null && !date.isBlank()) {
            try { travelDate = java.time.LocalDate.parse(date); }
            catch (Exception ignored) {}
        }

        final java.time.LocalDate finalDate = travelDate;
        final boolean isToday = finalDate != null && finalDate.equals(today);

        List<Bus> filtered = buses.stream().filter(bus -> {
            // Always exclude fully booked
            if (bus.getAvailableSeats() != null && bus.getAvailableSeats() <= 0) return false;

            // For today: exclude departed buses
            if (isToday && bus.getDepartureTime() != null && !bus.getDepartureTime().isBlank()) {
                try {
                    java.time.LocalTime dep = java.time.LocalTime.parse(
                        bus.getDepartureTime().trim(),
                        java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                    );
                    if (java.time.LocalTime.now().isAfter(dep)) return false;
                } catch (Exception ignored) {}
            }
            return true;
        }).collect(java.util.stream.Collectors.toList());

        if (filtered.isEmpty()) {
            String msg = isToday
                ? "No buses available from " + from + " to " + to + " for today. All buses have departed or are fully booked."
                : "No buses available from " + from + " to " + to;
            throw new BusException(msg);
        }

        return filtered;
    }

    public List<Bus> getAllBuses(String token) throws BusException, LoginException {
        authService.resolveSession(token);
        List<Bus> buses = busRepo.findAll();
        if (buses.isEmpty()) throw new BusException("No buses found");
        return buses;
    }

    public List<Bus> getBusesByType(String busType, String token) throws BusException, LoginException {
        authService.resolveSession(token);
        List<Bus> buses = busRepo.findByBusType(busType);
        if (buses.isEmpty()) throw new BusException("No buses found of type: " + busType);
        return buses;
    }
}
