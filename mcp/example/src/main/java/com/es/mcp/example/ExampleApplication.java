package com.es.mcp.example;

import java.util.List;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.es.mcp.example.services.ShoppingCartService;

@SpringBootApplication
public class ExampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExampleApplication.class, args);
	}

	@Bean
	public List<ToolCallback> tools(ShoppingCartService shoppingCart) {
		return List.of(ToolCallbacks.from(shoppingCart));
	}


}
