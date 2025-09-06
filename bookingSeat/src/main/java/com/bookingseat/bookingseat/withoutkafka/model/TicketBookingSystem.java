package com.bookingseat.bookingseat.withoutkafka.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TicketBookingSystem {
    private final List<Seat> seats = new ArrayList<>();

    public TicketBookingSystem(int totalSeats) {
        for (int i = 1; i <= totalSeats; i++) {
            seats.add(new Seat(i));
        }
    }

    public Seat getAvailableSeat() {
        synchronized (seats) {
            for (Seat seat : seats) {
                if (!seat.isBooked()) return seat;
            }
        }
        return null;
    }

    public boolean bookSeat(Seat seat) {
        return seat.book();
    }

    public List<Seat> getSeats() {
        return seats;
    }

    // Booking simulation for multiple users using thread pool
    public void simulateBookings(int numUsers, int poolSize) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);

        for (int i = 1; i <= numUsers; i++) {
            final int userId = i;
            executor.submit(() -> processBooking(userId));
        }

        executor.shutdown();
        executor.awaitTermination(10, java.util.concurrent.TimeUnit.MINUTES);
    }

    private void processBooking(int userId) {
        // CPU-bound: generate ticket code
        String ticketCode = generateTicketCode(userId);

        // IO-bound: simulate database write
        try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        Seat seat = getAvailableSeat();
        if (seat != null && bookSeat(seat)) {
            System.out.println("User " + userId + " booked seat " + seat.getSeatNumber() + " TicketCode: " + ticketCode);
        } else {
            System.out.println("User " + userId + " failed to book a seat");
        }
    }

    private String generateTicketCode(int userId) {
        // CPU-bound task: simulate computation
        long code = 0;
        for (int i = 0; i < 100_000; i++) code += (userId + i) % 100;
        return "TICKET-" + code;
    }
}

