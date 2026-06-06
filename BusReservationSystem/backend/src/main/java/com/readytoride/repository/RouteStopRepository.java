package com.readytoride.repository;

import com.readytoride.model.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteStopRepository extends JpaRepository<RouteStop, Integer> {
    List<RouteStop> findByBusIdOrderByStopOrder(Integer busId);
    void deleteByBusId(Integer busId);
}
