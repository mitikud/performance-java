package com.order.order;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class PerfTuningDemo {

    private static final int THREADS = Runtime.getRuntime().availableProcessors();
    private static final int TASKS = 100;

    public static void main(String[] args) throws Exception {
        // 1. Setup HikariCP
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:postgresql://localhost:5432/testdb");
        hikariConfig.setUsername("postgres");
        hikariConfig.setPassword("password");
        hikariConfig.setMaximumPoolSize(THREADS * 2);
        HikariDataSource ds = new HikariDataSource(hikariConfig);

        // 2. Setup Kafka Producer
        Properties kafkaProps = new Properties();
        kafkaProps.put("bootstrap.servers", "localhost:9092");
        kafkaProps.put("acks", "1");
        kafkaProps.put("batch.size", 32768);
        kafkaProps.put("linger.ms", 5);
        kafkaProps.put("compression.type", "snappy");
        kafkaProps.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        kafkaProps.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        KafkaProducer<String, String> producer = new KafkaProducer<>(kafkaProps);

        // 3. Thread Pool
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);

        long start = System.currentTimeMillis();

        for (int i = 0; i < TASKS; i++) {
            int taskId = i;
            executor.submit(() -> {
                try (Connection conn = ds.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(
                             "INSERT INTO orders (product, quantity, status) VALUES (?, ?, ?) RETURNING id")) {

                    // Simulate order creation
                    String product = "Product-" + taskId;
                    int quantity = ThreadLocalRandom.current().nextInt(1, 10);
                    stmt.setString(1, product);
                    stmt.setInt(2, quantity);
                    stmt.setString(3, "PENDING");

                    var rs = stmt.executeQuery();
                    if (rs.next()) {
                        int orderId = rs.getInt(1);

                        // Send Kafka event asynchronously
                        producer.send(new ProducerRecord<>("orders-topic",
                                String.valueOf(orderId),
                                "Order " + orderId + " created for " + product));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);
        producer.flush();
        producer.close();
        ds.close();

        long end = System.currentTimeMillis();
        System.out.println("All tasks completed in " + (end - start) + " ms");
    }
}
