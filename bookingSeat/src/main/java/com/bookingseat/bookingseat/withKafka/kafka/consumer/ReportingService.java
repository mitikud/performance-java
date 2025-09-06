package com.bookingseat.bookingseat.withKafka.kafka.consumer;

import com.bookingseat.bookingseat.withKafka.common.BookingEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class ReportingService {

    private final KafkaConsumer<String, BookingEvent> consumer;
    private final ConcurrentHashMap<Integer, BookingEvent> bookedSeats = new ConcurrentHashMap<>();

    public ReportingService() {
        consumer = createKafkaConsumer();
    }

    private KafkaConsumer<String, BookingEvent> createKafkaConsumer() {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", "reporting-service");
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("value.deserializer", "org.springframework.kafka.support.serializer.JsonDeserializer");
        props.put("spring.json.trusted.packages", "*");
        return new KafkaConsumer<>(props);
    }

    public void listen() {
        consumer.subscribe(Collections.singletonList("booking-events"));
        while (true) {
            ConsumerRecords<String, BookingEvent> records = consumer.poll(Duration.ofMillis(100));
            for (ConsumerRecord<String, BookingEvent> record : records) {
                BookingEvent event = record.value();
                bookedSeats.put(event.getSeatNumber(), event);
                System.out.println("ReportingService: Received booking for seat " + event.getSeatNumber());
            }
        }
    }

    public ConcurrentHashMap<Integer, BookingEvent> getBookedSeats() {
        return bookedSeats;
    }
}
