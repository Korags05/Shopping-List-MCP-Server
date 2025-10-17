package com.example.mcp_shopping_list;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class McpShoppingListApplication {

	public static void main(String[] args) {
		SpringApplication.run(McpShoppingListApplication.class, args);
	}

    // This bean exposes our ShoppingCart tools to the MCP framework
    @Bean
    public List<ToolCallback> shoppingCartToolCallbacks(ShoppingCart shoppingCart) {
        // The ShoppingCart service is auto-injected by Spring
        return List.of(ToolCallbacks.from(shoppingCart));
    }
}
