package com.busapp.bus_app.service;

import org.springframework.stereotype.Service;

import com.busapp.bus_app.model.BusRoute;
import com.busapp.bus_app.repository.BusRouteRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BusRouteService {
    private final BusRouteRepository repository;

    public BusRouteService(BusRouteRepository repository) {
        this.repository = repository;
    }

    public Optional<BusRoute> getBusRouteByNumber(String busNo) {
        return repository.findByBusNo(busNo);
    }
    public List<String> getBusNumbersByStop(String stop) {
        List<BusRoute> routes = repository.findByStopsContaining(stop);
        return routes.stream()
                     .map(BusRoute::getBusNo)
                     .distinct()
                     .collect(Collectors.toList());
    }
    
    
}