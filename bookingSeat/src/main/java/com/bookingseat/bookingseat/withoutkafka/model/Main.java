package com.bookingseat.bookingseat.withoutkafka.model;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int totalSeats = 50;
        int totalUsers = 100;
        int poolSize = 10; // Thread pool size

        TicketBookingSystem bookingSystem = new TicketBookingSystem(totalSeats);

        long memBefore = usedMemory();
        long start = System.currentTimeMillis();

        bookingSystem.simulateBookings(totalUsers, poolSize);

        long end = System.currentTimeMillis();
        long memAfter = usedMemory();

        System.out.println("\n=== Performance Metrics ===");
        System.out.println("Total time: " + (end - start) + " ms");
        System.out.println("Memory used: " + (memAfter - memBefore) / 1024 + " KB");
    }

    private static long usedMemory() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println(runtime);
        return runtime.totalMemory() - runtime.freeMemory();
    }
}

