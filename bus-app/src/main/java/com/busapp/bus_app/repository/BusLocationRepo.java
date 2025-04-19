package com.busapp.bus_app.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.busapp.bus_app.model.BusLocation;

@Repository
public interface BusLocationRepo extends MongoRepository<BusLocation, String> {
    BusLocation findByBusUid(String busUid);

    List<BusLocation> findAll();
}
