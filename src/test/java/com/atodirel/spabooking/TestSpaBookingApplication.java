package com.atodirel.spabooking;

import org.springframework.boot.SpringApplication;

public class TestSpaBookingApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpaBookingApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
