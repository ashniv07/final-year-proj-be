package com.busapp.bus_app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.busapp.bus_app.DTO.BusLocationDto;
import com.busapp.bus_app.service.BusLocationService;
@CrossOrigin(origins = "*")

@RestController

public class BusLocationController {

    @Autowired
    private BusLocationService locationService;

    @PostMapping("/bus-location")
    public ResponseEntity<String> updateBusLocation(@RequestBody BusLocationDto dto) {
        locationService.updateBusLocation(dto);
        return ResponseEntity.ok("Location updated");
    }

    @GetMapping("/location/{busUid}")
    public double[] getBusLocation(@PathVariable String busUid) {
        return locationService.getLatLongByBusUid(busUid);
    }

    @GetMapping("/all-bus-ids")
    public List<String> getAllBusUids() {
        return locationService.getAllBusUids();
    }
}

