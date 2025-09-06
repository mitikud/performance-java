package com.bookingseat.bookingseat.withKafka;

import com.bookingseat.bookingseat.withKafka.kafka.producer.BookingService;

public class RunMain {
    public static void main(String[] args) throws InterruptedException {
        int totalSeats = 50;
        int totalUsers = 100;
        int poolSize = 10;

        BookingService bookingService = new BookingService(totalSeats);

        long memBefore = usedMemory();
        long start = System.currentTimeMillis();

        // Start bookings
        bookingService.simulateBookings(totalUsers, poolSize);

        long end = System.currentTimeMillis();
        long memAfter = usedMemory();

        System.out.println("\n=== Performance Metrics ===");
        System.out.println("Total time: " + (end - start) + " ms");
        System.out.println("Memory used: " + (memAfter - memBefore) / 1024 + " KB");
    }

    private static long usedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
}
