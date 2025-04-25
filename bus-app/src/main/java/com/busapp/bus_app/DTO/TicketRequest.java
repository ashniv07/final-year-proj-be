package com.busapp.bus_app.DTO;


import lombok.Data;

@Data
public class TicketRequest {
    private String userId;
    private String busNo;
    private String source;
    private String destination;
}
