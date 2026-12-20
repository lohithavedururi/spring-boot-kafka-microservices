package com.lohitha.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
* Sample/demo application by Lohitha Vedururi.
* Demonstrates Spring Boot + Kafka idempotent consumers, DLQ handling,
* PostgreSQL persistence and Redis caching. No employer code.
*/
@SpringBootApplication
@EnableCaching
public class OrdersApplication {
public static void main(String[] args) {
SpringApplication.run(OrdersApplication.class, args);
}
}
