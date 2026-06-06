package com.readytoride.repository;

import com.readytoride.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusRepository extends JpaRepository<Bus, Integer> {
    List<Bus> findByBusType(String busType);
    List<Bus> findByRouteFromIgnoreCaseAndRouteToIgnoreCase(String routeFrom, String routeTo);
}
