package com.medical.goodAndBad;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;

import java.util.Properties;
import java.util.concurrent.ExecutionException;

public class KafkaPerfExample {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("acks", "1"); // performance vs durability tradeoff
        props.put("batch.size", 16384); // batch messages
        props.put("linger.ms", 5); // wait a few ms to batch more
        props.put("compression.type", "snappy"); // faster compression
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        Producer<String, String> producer = new KafkaProducer<>(props);

        // BAD: Send synchronously (slower)
        long start = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
//            producer.send(new ProducerRecord<>("perf-topic", "key-" + i, "message-" + i)).join();
            producer.send(new ProducerRecord<>("perf-topic", "key-" + i, "message-" + i)).get();
        }
        System.out.println("Sync took " + (System.currentTimeMillis() - start) + "ms");

        // GOOD: Send asynchronously (faster)
        start = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
            producer.send(new ProducerRecord<>("perf-topic", "key-" + i, "message-" + i));
        }
        producer.flush();
        System.out.println("Async took " + (System.currentTimeMillis() - start) + "ms");

        producer.close();
    }

}
