package com.readytoride.controller;

import com.readytoride.exception.LoginException;
import com.readytoride.exception.RouteException;
import com.readytoride.model.Route;
import com.readytoride.service.RouteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    @Autowired private RouteService routeService;

    @PostMapping
    public ResponseEntity<Route> addRoute(@Valid @RequestBody Route route,
                                          @RequestParam String token) throws RouteException, LoginException {
        return ResponseEntity.status(HttpStatus.CREATED).body(routeService.addRoute(route, token));
    }

    @PutMapping
    public ResponseEntity<Route> updateRoute(@RequestBody Route route,
                                             @RequestParam String token) throws RouteException, LoginException {
        return ResponseEntity.ok(routeService.updateRoute(route, token));
    }

    @DeleteMapping("/{routeId}")
    public ResponseEntity<Route> deleteRoute(@PathVariable Integer routeId,
                                             @RequestParam String token) throws RouteException, LoginException {
        return ResponseEntity.ok(routeService.deleteRoute(routeId, token));
    }

    @GetMapping("/{routeId}")
    public ResponseEntity<Route> getRoute(@PathVariable Integer routeId,
                                          @RequestParam String token) throws RouteException, LoginException {
        return ResponseEntity.ok(routeService.getRoute(routeId, token));
    }

    @GetMapping
    public ResponseEntity<List<Route>> getAllRoutes(@RequestParam String token) throws RouteException, LoginException {
        return ResponseEntity.ok(routeService.getAllRoutes(token));
    }
}
