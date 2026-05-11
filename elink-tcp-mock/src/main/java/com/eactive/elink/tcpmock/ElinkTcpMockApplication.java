package com.eactive.elink.tcpmock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ElinkTcpMockApplication {

	public static void main(String[] args) {
		SpringApplication.run(ElinkTcpMockApplication.class, args);
	}
}
