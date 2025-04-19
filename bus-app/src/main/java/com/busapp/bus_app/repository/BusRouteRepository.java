package com.busapp.bus_app.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.busapp.bus_app.model.BusRoute;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface BusRouteRepository extends MongoRepository<BusRoute, String> {
    Optional<BusRoute> findByBusNo(String busNo);

    List<BusRoute> findByStopsContaining(String stop);
}