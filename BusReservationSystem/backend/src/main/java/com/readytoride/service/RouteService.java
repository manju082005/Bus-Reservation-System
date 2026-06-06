package com.readytoride.service;

import com.readytoride.exception.LoginException;
import com.readytoride.exception.RouteException;
import com.readytoride.model.Route;
import com.readytoride.repository.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RouteService {

    @Autowired private RouteRepository routeRepo;
    @Autowired private AuthService authService;

    public Route addRoute(Route route, String token) throws RouteException, LoginException {
        authService.requireAdmin(token);
        routeRepo.findByRouteFromIgnoreCaseAndRouteToIgnoreCase(route.getRouteFrom(), route.getRouteTo())
                .ifPresent(r -> { throw new RuntimeException(
                        "Route already exists: " + route.getRouteFrom() + " → " + route.getRouteTo()); });
        route.setBuslist(new ArrayList<>());
        return routeRepo.save(route);
    }

    public Route updateRoute(Route route, String token) throws RouteException, LoginException {
        authService.requireAdmin(token);
        Route existing = routeRepo.findById(route.getRouteId())
                .orElseThrow(() -> new RouteException("Route not found with id: " + route.getRouteId()));

        if (!existing.getBuslist().isEmpty())
            throw new RouteException("Cannot update route — buses are already scheduled on it");

        if (route.getRouteFrom() != null) existing.setRouteFrom(route.getRouteFrom());
        if (route.getRouteTo()   != null) existing.setRouteTo(route.getRouteTo());
        if (route.getDistance()  != null) existing.setDistance(route.getDistance());

        return routeRepo.save(existing);
    }

    public Route deleteRoute(Integer routeId, String token) throws RouteException, LoginException {
        authService.requireAdmin(token);
        Route route = routeRepo.findById(routeId)
                .orElseThrow(() -> new RouteException("Route not found with id: " + routeId));

        if (!route.getBuslist().isEmpty())
            throw new RouteException("Cannot delete route — buses are scheduled on it");

        routeRepo.delete(route);
        return route;
    }

    public Route getRoute(Integer routeId, String token) throws RouteException, LoginException {
        authService.resolveSession(token);
        return routeRepo.findById(routeId)
                .orElseThrow(() -> new RouteException("Route not found with id: " + routeId));
    }

    public List<Route> getAllRoutes(String token) throws RouteException, LoginException {
        authService.resolveSession(token);
        List<Route> routes = routeRepo.findAll();
        if (routes.isEmpty()) throw new RouteException("No routes found");
        return routes;
    }
}
