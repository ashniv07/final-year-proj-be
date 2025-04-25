package com.busapp.bus_app.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document("users")
@Data
public class User {
    @Id
    private String id;
    private String username;
    private String password;
    private String phono;
    private List<Ticket> tickets;

    // getters and setters
}
