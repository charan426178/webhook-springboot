package springMvc.service;

import springMvc.config.UserConfig;
import springMvc.util.ApiConstants;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final UserConfig config;
    private final SqlService sqlService;

    public WebhookService(UserConfig config, SqlService sqlService) {
        this.config = config;
        this.sqlService = sqlService;
    }

    public void execute() {

        RestTemplate restTemplate = new RestTemplate();

        try {
            // =========================
            // STEP 1: GENERATE WEBHOOK
            // =========================

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", config.getName());
            requestBody.put("regNo", config.getRegNo());
            requestBody.put("email", config.getEmail());

            HttpHeaders genHeaders = new HttpHeaders();
            genHeaders.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> genEntity =
                    new HttpEntity<>(requestBody, genHeaders);

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            ApiConstants.GENERATE_URL,
                            genEntity,
                            Map.class);

            Map body = response.getBody();

            String webhookUrl = (String) body.get("webhook");
            String token = (String) body.get("accessToken");

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("TOKEN: " + token);
            System.out.println("Webhook generated!");

            // =========================
            // STEP 2: GENERATE SQL
            // =========================

            String finalQuery = sqlService.getFinalQuery(config.getRegNo());

            // remove line breaks for safety
            finalQuery = finalQuery.replace("\n", " ").trim();

            System.out.println("\nGenerated SQL:\n" + finalQuery);

            // =========================
            // STEP 3: SUBMIT ANSWER
            // =========================

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // IMPORTANT: do NOT use Bearer
            headers.set("Authorization", token);

            Map<String, String> answerBody = new HashMap<>();
            answerBody.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> entity =
                    new HttpEntity<>(answerBody, headers);

            ResponseEntity<String> result =
                    restTemplate.exchange(
                            webhookUrl,
                            HttpMethod.POST,
                            entity,
                            String.class);

            System.out.println("\nSERVER RESPONSE:");
            System.out.println(result.getBody());

            System.out.println("\n✅ SUCCESSFULLY SUBMITTED!");

        } catch (Exception e) {
            System.out.println("\n❌ ERROR OCCURRED:");
            e.printStackTrace();
        }
    }
}
