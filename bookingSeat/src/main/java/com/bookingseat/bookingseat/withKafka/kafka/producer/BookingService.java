package com.bookingseat.bookingseat.withKafka.kafka.producer;

import com.bookingseat.bookingseat.withKafka.common.BookingEvent;
import com.bookingseat.bookingseat.withoutkafka.model.Seat;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingService {

    private final List<Seat> seats = new ArrayList<>();
    private final KafkaProducer<String, BookingEvent> producer;
    private final String topic = "booking-events";

    public BookingService(int totalSeats) {
        for (int i = 1; i <= totalSeats; i++) seats.add(new Seat(i));
        producer = createKafkaProducer();
    }

    private KafkaProducer<String, BookingEvent> createKafkaProducer() {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("value.serializer", "org.springframework.kafka.support.serializer.JsonSerializer");
        return new KafkaProducer<>(props);
    }

    public void simulateBookings(int totalUsers, int poolSize) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);

        for (int i = 1; i <= totalUsers; i++) {
            final int userId = i;
            executor.submit(() -> processBooking(userId));
        }

        executor.shutdown();
        executor.awaitTermination(10, java.util.concurrent.TimeUnit.MINUTES);
        producer.close();
    }

    private void processBooking(int userId) {
        String ticketCode = generateTicketCode(userId);
        try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        Seat seat = getAvailableSeat();
        if (seat != null && seat.book()) {
            System.out.println("User " + userId + " booked seat " + seat.getSeatNumber());
            // Send Kafka event
            producer.send(new ProducerRecord<>(topic, String.valueOf(userId),
                    new BookingEvent(userId, seat.getSeatNumber(), ticketCode)));
        } else {
            System.out.println("User " + userId + " failed to book a seat");
        }
    }

    private String generateTicketCode(int userId) {
        long code = 0;
        for (int i = 0; i < 100_000; i++) code += (userId + i) % 100;
        return "TICKET-" + code;
    }

    private synchronized Seat getAvailableSeat() {
        for (Seat seat : seats) if (!seat.isBooked()) return seat;
        return null;
    }
}
