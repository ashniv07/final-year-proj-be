package com.busapp.bus_app.service;

import com.busapp.bus_app.model.SeatCount;
import com.busapp.bus_app.model.Ticket;
import com.busapp.bus_app.repository.SeatCountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SeatCountService {

    @Autowired
    private SeatCountRepository seatCountRepository;

    public SeatCount generateTicket(String busNo, String source, String destination) {
        Optional<SeatCount> seatData = seatCountRepository.findByBusNo(busNo);
        SeatCount seatCount;
    
        if (seatData.isPresent()) {
            seatCount = seatData.get();
        } else {
            // Create a new bus with default values
            seatCount = new SeatCount();
            seatCount.setBusNo(busNo);
            seatCount.setCurrentCount(0);
            seatCount.setCapacity(7); // Always 50 seats
            seatCount.setStatus("Normal");
            seatCount.setTickets(new ArrayList<>());
        }
    
        // Create a new ticket
        Ticket newTicket = new Ticket();
        newTicket.setTicketId(UUID.randomUUID().toString());
        newTicket.setBusNo(busNo);
        newTicket.setSource(source);
        newTicket.setDestination(destination);
        newTicket.setIssuedAt(LocalDateTime.now());
    
        // Add ticket and update count
        seatCount.getTickets().add(newTicket);
        seatCount.setCurrentCount(seatCount.getCurrentCount() + 1);
    
        // Dynamically update status
        if (seatCount.getCurrentCount() >= seatCount.getCapacity()) {
            seatCount.setStatus("Crowded");
        } else {
            seatCount.setStatus("Normal");
        }
    
        return seatCountRepository.save(seatCount);
    }

    public SeatCount decreaseSeatCount(String busNo, String ticketId) {
        Optional<SeatCount> seatData = seatCountRepository.findByBusNo(busNo);

        if (seatData.isPresent()) {
            SeatCount seatCount = seatData.get();

            // Remove ticket by ID
            seatCount.getTickets().removeIf(ticket -> ticket.getTicketId().equals(ticketId));

            // Decrease count (with safeguard)
            seatCount.setCurrentCount(Math.max(seatCount.getCurrentCount() - 1, 0));

            // Update status
            if (seatCount.getCurrentCount() >= seatCount.getCapacity()) {
                seatCount.setStatus("Crowded");
            } else {
                seatCount.setStatus("normal");
            }

            return seatCountRepository.save(seatCount);
        } else {
            throw new RuntimeException("Bus not found");
        }
    }
    public String getCrowdStatus(String busNo) {
        Optional<SeatCount> seatData = seatCountRepository.findByBusNo(busNo);
    
        if (seatData.isPresent()) {
            return seatData.get().getStatus(); // Returns "Normal" or "Crowded"
        } else {
            throw new RuntimeException("Bus not found");
        }
    }
}
