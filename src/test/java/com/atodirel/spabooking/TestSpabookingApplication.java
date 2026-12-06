package com.atodirel.spabooking;

import org.springframework.boot.SpringApplication;

public class TestSpabookingApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpabookingApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
