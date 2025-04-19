package com.busapp.bus_app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.busapp.bus_app.DTO.BusLocationDto;
import com.busapp.bus_app.model.BusLocation;
import com.busapp.bus_app.repository.BusLocationRepo;

@Service
public class BusLocationService {

    @Autowired
    private BusLocationRepo repo;

    public void updateBusLocation(BusLocationDto dto) {
        BusLocation location = repo.findById(dto.getBusUid()).orElse(new BusLocation());
        location.setBusUid(dto.getBusUid());
        location.setLatitude(dto.getLatitude());
        location.setLongitude(dto.getLongitude());
        location.setUpdatedAt(LocalDateTime.now());
        repo.save(location);
    }

    public double[] getLatLongByBusUid(String busUid) {
        BusLocation busLocation = repo.findByBusUid(busUid);
        if (busLocation != null) {
            return new double[] { busLocation.getLatitude(), busLocation.getLongitude() };
        } else {
            throw new RuntimeException("Bus ID not found");
        }
    }

    public List<String> getAllBusUids() {
        List<BusLocation> locations = repo.findAll();
        return locations.stream()
                        .map(BusLocation::getBusUid)
                        .collect(Collectors.toList());
    }
    
}
