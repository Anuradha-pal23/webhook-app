package com.bfh.webhookapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhookappApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhookappApplication.class, args);
    }

    @Bean
    CommandLineRunner run() {
        return args -> {

            RestTemplate restTemplate = new RestTemplate();

            // 1️⃣ Generate webhook
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", "Anuradha Pal");
            requestBody.put("regNo", "REG28"); // add REG prefix if required
            requestBody.put("email", "anuradhakp2004@gmail.com");

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, requestBody, Map.class);

            String webhookUrl = (String) response.getBody().get("webhook");
            String accessToken = (String) response.getBody().get("accessToken");

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Token: " + accessToken);

            // 2️⃣ Final SQL query
            String finalQuery =
                    "SELECT d.department_name AS DEPARTMENT_NAME, " +
                            "ROUND(AVG(e.age),2) AS AVERAGE_AGE, " +
                            "GROUP_CONCAT(CONCAT(e.first_name,' ',e.last_name)) AS EMPLOYEES " +
                            "FROM employees e " +
                            "JOIN departments d ON e.department_id=d.department_id " +
                            "WHERE e.salary>70000 AND e.age < (" +
                            "SELECT AVG(e2.age) FROM employees e2 " +
                            "WHERE e2.department_id=e.department_id AND e2.salary>70000) " +
                            "GROUP BY d.department_name " +
                            "ORDER BY d.department_name DESC";

            // 3️⃣ Set headers with Bearer token
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + accessToken);

            // 4️⃣ Prepare body
            Map<String, String> finalBody = new HashMap<>();
            finalBody.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> entity =
                    new HttpEntity<>(finalBody, headers);

            // 5️⃣ Submit SQL solution
            ResponseEntity<String> finalResponse =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("Submission Response: " + finalResponse.getBody());
        };
    }
}
