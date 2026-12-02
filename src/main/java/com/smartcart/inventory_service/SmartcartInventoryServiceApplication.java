package com.smartcart.inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SmartcartInventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartcartInventoryServiceApplication.class, args);
	}

}
