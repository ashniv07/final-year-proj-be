package com.busapp.bus_app.service;

import com.busapp.bus_app.model.SeatCount;
import com.busapp.bus_app.model.Ticket;
import com.busapp.bus_app.model.User;
import com.busapp.bus_app.repository.SeatCountRepository;
import com.busapp.bus_app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SeatCountService {

    @Autowired
    private SeatCountRepository seatCountRepository;

    @Autowired
    private UserRepository userRepository;

    public SeatCount generateTicket(String busNo, String source, String destination, String userId) {
        Optional<SeatCount> seatData = seatCountRepository.findByBusNo(busNo);
        SeatCount seatCount;

        if (seatData.isPresent()) {
            seatCount = seatData.get();
        } else {
            seatCount = new SeatCount();
            seatCount.setBusNo(busNo);
            seatCount.setCurrentCount(0);
            seatCount.setCapacity(7); 
            seatCount.setStatus("Normal");
            seatCount.setTickets(new ArrayList<>());
        }

        // Create new ticket
        Ticket newTicket = new Ticket();
        newTicket.setTicketId(UUID.randomUUID().toString());
        newTicket.setBusNo(busNo);
        newTicket.setSource(source);
        newTicket.setDestination(destination);
        newTicket.setIssuedAt(LocalDateTime.now());

        // Save ticket in SeatCount
        seatCount.getTickets().add(newTicket);
        seatCount.setCurrentCount(seatCount.getCurrentCount() + 1);
        seatCount.setStatus(seatCount.getCurrentCount() >= seatCount.getCapacity() ? "Crowded" : "Normal");
        seatCountRepository.save(seatCount);

        // Save ticket in User
        Optional<User> userData = userRepository.findById(userId);
        if (userData.isPresent()) {
            User user = userData.get();
            if (user.getTickets() == null) {
                user.setTickets(new ArrayList<>());
            }
            user.getTickets().add(newTicket);
            userRepository.save(user);
        }

        return seatCount;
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
            seatCount.setStatus(seatCount.getCurrentCount() >= seatCount.getCapacity() ? "Crowded" : "Normal");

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
