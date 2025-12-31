package com.example.aichatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiChatbotApplication {

	public static void main(String[] args) {
		System.out.println("JVM TZ = " + java.util.TimeZone.getDefault().getID());
		System.out.println(System.getenv("OPENAI_API_KEY"));
		SpringApplication.run(AiChatbotApplication.class, args);
	}

}
