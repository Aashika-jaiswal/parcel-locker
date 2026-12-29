package com.example.parcel.locker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ParcelLockerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ParcelLockerApplication.class, args);
	}

}
