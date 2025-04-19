package com.busapp.bus_app.controller;

import com.busapp.bus_app.model.Location;
import com.busapp.bus_app.repository.LocationRepository;
import com.busapp.bus_app.service.AStarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@SuppressWarnings("unused")
@RestController
@RequestMapping("/api/astar")
public class AStarController {

    @Autowired
    private AStarService aStarService;

    @Autowired
    private LocationRepository locationRepository;

    @GetMapping("/alternate-route")
    public List<Map<String, Object>> getAlternateRoute(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String crowdedBusNo
    ) {
        // Check if source and destination exist in the location repository
        Optional<Location> sourceLoc = locationRepository.findByStopname(source);
        Optional<Location> destLoc = locationRepository.findByStopname(destination);

        if (sourceLoc.isEmpty() || destLoc.isEmpty()) {
            return List.of(Map.of("message", "Invalid source or destination."));
        }

        // Use the A* service method to find an alternate route
        return aStarService.findAlternateRoute(source, destination, crowdedBusNo);
    }
}
