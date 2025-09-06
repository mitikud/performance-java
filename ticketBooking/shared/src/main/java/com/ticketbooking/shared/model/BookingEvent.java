package com.ticketbooking.shared.model;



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
    public int getUserId() { return userId; }
    public int getSeatNumber() { return seatNumber; }
    public String getTicketCode() { return ticketCode; }
}

