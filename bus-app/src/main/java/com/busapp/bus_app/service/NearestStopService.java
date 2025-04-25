package com.busapp.bus_app.service;

import com.busapp.bus_app.model.BusRoute;
import com.busapp.bus_app.model.Location;
import com.busapp.bus_app.repository.BusRouteRepository;
import com.busapp.bus_app.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NearestStopService {

    @Autowired
    private BusRouteRepository busRouteRepo;

    @Autowired
    private LocationRepository locationRepo;

    public Location getNearestStop(String busNo, double userLat, double userLon) {
        Optional<BusRoute> optionalRoute = busRouteRepo.findByBusNo(busNo);

        if (optionalRoute.isEmpty()) return null;

        BusRoute route = optionalRoute.get();
        List<String> stopNames = route.getStops();

        if (stopNames == null || stopNames.isEmpty()) return null;

        List<Location> routeStops = locationRepo.findByStopnameIn(stopNames);

        return routeStops.stream()
                .min((a, b) -> {
                    double distA = calculateDistance(userLat, userLon, a.getLat(), a.getLon());
                    double distB = calculateDistance(userLat, userLon, b.getLat(), b.getLon());
                    return Double.compare(distA, distB);
                })
                .orElse(null); // return null if no stops found
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) *
                   Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public Location getNearestGeneralStop(double userLat, double userLon) {
        List<Location> allStops = locationRepo.findAll();
    
        return allStops.stream()
                .min((a, b) -> {
                    double distA = calculateDistance(userLat, userLon, a.getLat(), a.getLon());
                    double distB = calculateDistance(userLat, userLon, b.getLat(), b.getLon());
                    return Double.compare(distA, distB);
                })
                .orElse(null); // return null if no stops found
    }
    
}
