package com.busapp.bus_app.repository;



import org.springframework.data.mongodb.repository.MongoRepository;

import com.busapp.bus_app.model.User;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    User findByUsername(String username);
}
    

