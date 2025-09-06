package com.bookingseat.bookingseat.withKafka.common;

public class BookingEvent {
    private int userId;
    private int seatNumber;
    private String ticketCode;

    public BookingEvent() {}

    public BookingEvent(int userId, int seatNumber, String ticketCode) {
        this.userId = userId;
        this.seatNumber = seatNumber;
        this.ticketCode = ticketCode;
    }

    // Getters and setters
    public int getUserId() { return userId; }
    public int getSeatNumber() { return seatNumber; }
    public String getTicketCode() { return ticketCode; }
}
