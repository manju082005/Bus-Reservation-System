package com.readytoride.service;

import com.readytoride.model.BusLocation;
import com.readytoride.model.Bus;
import com.readytoride.repository.BusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BusTrackingService {

    @Autowired private SimpMessagingTemplate messagingTemplate;
    @Autowired private BusRepository busRepo;

    // City coordinates map
    private static final Map<String, double[]> CITY_COORDS = new HashMap<>();
    static {
        CITY_COORDS.put("Chennai",        new double[]{13.0827, 80.2707});
        CITY_COORDS.put("Coimbatore",     new double[]{11.0168, 76.9558});
        CITY_COORDS.put("Madurai",        new double[]{9.9252,  78.1198});
        CITY_COORDS.put("Trichy",         new double[]{10.7905, 78.7047});
        CITY_COORDS.put("Salem",          new double[]{11.6643, 78.1460});
        CITY_COORDS.put("Tirunelveli",    new double[]{8.7139,  77.7567});
        CITY_COORDS.put("Bangalore",      new double[]{12.9716, 77.5946});
        CITY_COORDS.put("Hyderabad",      new double[]{17.3850, 78.4867});
        CITY_COORDS.put("Mumbai",         new double[]{19.0760, 72.8777});
        CITY_COORDS.put("Pune",           new double[]{18.5204, 73.8567});
        CITY_COORDS.put("Delhi",          new double[]{28.6139, 77.2090});
        CITY_COORDS.put("Agra",           new double[]{27.1767, 78.0081});
        CITY_COORDS.put("Jaipur",         new double[]{26.9124, 75.7873});
        CITY_COORDS.put("Kochi",          new double[]{9.9312,  76.2673});
        CITY_COORDS.put("Vijayawada",     new double[]{16.5062, 80.6480});
        CITY_COORDS.put("Visakhapatnam",  new double[]{17.6868, 83.2185});
        CITY_COORDS.put("Kolkata",        new double[]{22.5726, 88.3639});
        CITY_COORDS.put("Bhubaneswar",    new double[]{20.2961, 85.8245});
        CITY_COORDS.put("Goa",            new double[]{15.2993, 74.1240});
        CITY_COORDS.put("Ooty",           new double[]{11.4102, 76.6950});
        CITY_COORDS.put("Kanyakumari",    new double[]{8.0883,  77.5385});
        CITY_COORDS.put("Pondicherry",    new double[]{11.9416, 79.8083});
        CITY_COORDS.put("Tirupati",       new double[]{13.6288, 79.4192});
        CITY_COORDS.put("Mysore",         new double[]{12.2958, 76.6394});
        CITY_COORDS.put("Nagpur",         new double[]{21.1458, 79.0882});
        CITY_COORDS.put("Ahmedabad",      new double[]{23.0225, 72.5714});
        CITY_COORDS.put("Chandigarh",     new double[]{30.7333, 76.7794});
        CITY_COORDS.put("Amritsar",       new double[]{31.6340, 74.8723});
        CITY_COORDS.put("Lucknow",        new double[]{26.8467, 80.9462});
        CITY_COORDS.put("Varanasi",       new double[]{25.3176, 82.9739});
        CITY_COORDS.put("Patna",          new double[]{25.5941, 85.1376});
        CITY_COORDS.put("Bhopal",         new double[]{23.2599, 77.4126});
        CITY_COORDS.put("Indore",         new double[]{22.7196, 75.8577});
        CITY_COORDS.put("Rameswaram",     new double[]{9.2876,  79.3129});
        CITY_COORDS.put("Nagercoil",      new double[]{8.1833,  77.4119});
        CITY_COORDS.put("Erode",          new double[]{11.3410, 77.7172});
        CITY_COORDS.put("Tiruppur",       new double[]{11.1085, 77.3411});
        CITY_COORDS.put("Thanjavur",      new double[]{10.7870, 79.1378});
        CITY_COORDS.put("Kumbakonam",     new double[]{10.9602, 79.3845});
        CITY_COORDS.put("Dindigul",       new double[]{10.3624, 77.9695});
        CITY_COORDS.put("Vellore",        new double[]{12.9165, 79.1325});
        CITY_COORDS.put("Thoothukudi",    new double[]{8.7642,  78.1348});
    }

    // In-memory bus progress state: busId → progress (0.0 to 1.0)
    private final Map<Integer, Double> busProgress = new ConcurrentHashMap<>();

    // Intermediate waypoints for known routes
    private static final Map<String, List<String>> ROUTE_WAYPOINTS = new HashMap<>();
    static {
        ROUTE_WAYPOINTS.put("Chennai-Coimbatore",   List.of("Chennai","Vellore","Salem","Erode","Coimbatore"));
        ROUTE_WAYPOINTS.put("Chennai-Madurai",      List.of("Chennai","Villupuram","Trichy","Dindigul","Madurai"));
        ROUTE_WAYPOINTS.put("Chennai-Bangalore",    List.of("Chennai","Krishnagiri","Hosur","Bangalore"));
        ROUTE_WAYPOINTS.put("Bangalore-Mumbai",     List.of("Bangalore","Pune","Mumbai"));
        ROUTE_WAYPOINTS.put("Delhi-Agra",           List.of("Delhi","Mathura","Agra"));
        ROUTE_WAYPOINTS.put("Mumbai-Pune",          List.of("Mumbai","Pune"));
        ROUTE_WAYPOINTS.put("Hyderabad-Vijayawada", List.of("Hyderabad","Vijayawada"));
        ROUTE_WAYPOINTS.put("Chennai-Trichy",       List.of("Chennai","Villupuram","Kumbakonam","Trichy"));
        ROUTE_WAYPOINTS.put("Coimbatore-Ooty",      List.of("Coimbatore","Ooty"));
        ROUTE_WAYPOINTS.put("Madurai-Rameswaram",   List.of("Madurai","Rameswaram"));
    }

    // Intermediate place names along routes (for display)
    private static final Map<String, List<String>> ROUTE_PLACES = new HashMap<>();
    static {
        ROUTE_PLACES.put("Chennai-Coimbatore",   List.of("Tambaram","Chengalpattu","Villupuram","Ulundurpet","Salem","Namakkal","Erode","Tiruppur"));
        ROUTE_PLACES.put("Chennai-Madurai",      List.of("Tambaram","Tindivanam","Villupuram","Trichy","Dindigul"));
        ROUTE_PLACES.put("Chennai-Bangalore",    List.of("Tambaram","Krishnagiri","Hosur","Electronic City"));
        ROUTE_PLACES.put("Bangalore-Mumbai",     List.of("Tumkur","Hubli","Belgaum","Kolhapur","Pune"));
        ROUTE_PLACES.put("Delhi-Agra",           List.of("Faridabad","Palwal","Mathura"));
        ROUTE_PLACES.put("Mumbai-Pune",          List.of("Thane","Khopoli","Lonavala","Khandala"));
        ROUTE_PLACES.put("Hyderabad-Vijayawada", List.of("Nalgonda","Miryalaguda","Nagarjunasagar"));
        ROUTE_PLACES.put("Chennai-Trichy",       List.of("Tindivanam","Villupuram","Ariyalur","Kumbakonam"));
    }

    /**
     * Called every 5 seconds — updates all active bus positions and broadcasts via WebSocket
     */
    @Scheduled(fixedRate = 5000)
    public void broadcastBusLocations() {
        List<Bus> buses = busRepo.findAll();
        for (Bus bus : buses) {
            if (bus.getAvailableSeats() < bus.getSeats()) { // only track buses with bookings
                BusLocation loc = computeLocation(bus);
                messagingTemplate.convertAndSend("/topic/bus/" + bus.getBusId(), loc);
            }
        }
    }

    /**
     * Get current location for a specific bus (REST polling fallback)
     */
    public BusLocation getCurrentLocation(Integer busId) {
        Bus bus = busRepo.findById(busId).orElse(null);
        if (bus == null) return null;
        return computeLocation(bus);
    }

    /**
     * Compute interpolated position along route
     */
    private BusLocation computeLocation(Bus bus) {
        double progress = busProgress.compute(bus.getBusId(), (id, prev) -> {
            if (prev == null) {
                // Start at a random point in the journey (simulate mid-journey)
                return 0.05 + Math.random() * 0.3;
            }
            double next = prev + (0.003 + Math.random() * 0.005); // ~0.3-0.8% per 5s
            return Math.min(next, 0.99);
        });

        String from = bus.getRouteFrom();
        String to   = bus.getRouteTo();

        double[] fromCoords = CITY_COORDS.getOrDefault(from, new double[]{13.0827, 80.2707});
        double[] toCoords   = CITY_COORDS.getOrDefault(to,   new double[]{11.0168, 76.9558});

        // Interpolate with slight road wobble
        double lat = fromCoords[0] + (toCoords[0] - fromCoords[0]) * progress + (Math.random()-0.5)*0.01;
        double lng = fromCoords[1] + (toCoords[1] - fromCoords[1]) * progress + (Math.random()-0.5)*0.01;

        // Determine current place name
        String routeKey = from + "-" + to;
        List<String> places = ROUTE_PLACES.getOrDefault(routeKey, List.of(from, to));
        int placeIdx = (int)(progress * places.size());
        placeIdx = Math.min(placeIdx, places.size()-1);
        String currentPlace = places.get(placeIdx);

        // Speed simulation
        double speed = 45 + Math.random() * 25;

        // ETA
        double remaining = 1.0 - progress;
        int etaMins = (int)(remaining * 240); // assume 4h journey
        String eta = etaMins > 60
            ? (etaMins/60) + "h " + (etaMins%60) + "m"
            : etaMins + " min";

        String status = progress >= 0.98 ? "ARRIVED" : progress < 0.05 ? "DEPARTING" : "ON_ROUTE";

        return BusLocation.builder()
                .busId(bus.getBusId())
                .busName(bus.getBusName())
                .routeFrom(from)
                .routeTo(to)
                .latitude(lat)
                .longitude(lng)
                .placeName("Near " + currentPlace)
                .area(currentPlace)
                .city(getNearestCity(lat, lng))
                .speedKmh(Math.round(speed * 10.0) / 10.0)
                .progressPercent(Math.round(progress * 1000.0) / 10.0)
                .status(status)
                .estimatedArrival(eta)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    private String getNearestCity(double lat, double lng) {
        String nearest = "En Route";
        double minDist = Double.MAX_VALUE;
        for (Map.Entry<String, double[]> e : CITY_COORDS.entrySet()) {
            double d = Math.sqrt(Math.pow(lat - e.getValue()[0], 2) + Math.pow(lng - e.getValue()[1], 2));
            if (d < minDist) { minDist = d; nearest = e.getKey(); }
        }
        return nearest;
    }

    public Map<String, double[]> getCityCoords() { return CITY_COORDS; }
    public Map<String, List<String>> getRouteWaypoints() { return ROUTE_WAYPOINTS; }
}
