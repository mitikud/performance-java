package com.bookingseat.bookingseat.withoutkafka.model;

public class Seat {
    private final int seatNumber;
    private boolean booked = false;

    public Seat(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public synchronized boolean book() {
        if (!booked) {
            booked = true;
            return true;
        }
        return false;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public boolean isBooked() {
        return booked;
    }
}

