package com.moyin.revenueflow;

import org.springframework.boot.SpringApplication;

public class TestRevenueflowApplication {

	public static void main(String[] args) {
		SpringApplication.from(RevenueflowApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
