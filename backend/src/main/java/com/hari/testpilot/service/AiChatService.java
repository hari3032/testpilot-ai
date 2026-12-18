package com.hari.testpilot.service;

import com.hari.testpilot.dto.ChatDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * "Ask TestPilot AI" chatbot.
 *
 * If OPENAI_API_KEY is configured, answers come from a real AI model through
 * Spring AI's ChatClient. If no key is configured (or the AI call fails), a
 * built-in rule-based QA assistant answers instead, so the demo always works.
 * The response "mode" field tells the frontend which path answered:
 * "spring-ai" or "built-in-fallback".
 */
@Service
public class AiChatService {

    private static final String SYSTEM_PROMPT = """
            You are TestPilot AI, a friendly QA assistant inside a test management tool.
            Help with: generating test scenarios and test cases, suggesting defect severity
            and priority, explaining STLC, SDLC, bug life cycle, smoke/sanity/regression
            testing, and drafting clear bug reports. Keep answers practical, structured
            with short bullet points, and suitable for a fresher QA / Java developer.
            """;

    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final String apiKey;

    public AiChatService(ObjectProvider<ChatClient.Builder> chatClientBuilder,
                         @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClientBuilder = chatClientBuilder;
        this.apiKey = apiKey;
    }

    public ChatDto.ChatResponse chat(String message) {
        if (isRealKeyConfigured()) {
            try {
                ChatClient client = chatClientBuilder.getObject().build();
                String reply = client.prompt()
                        .system(SYSTEM_PROMPT)
                        .user(message)
                        .call()
                        .content();
                if (reply != null && !reply.isBlank()) {
                    return new ChatDto.ChatResponse(reply, "spring-ai");
                }
            } catch (Exception ex) {
                // Fall through to the built-in assistant so the demo never breaks.
                System.out.println("Spring AI call failed, using fallback: " + ex.getMessage());
            }
        }
        return new ChatDto.ChatResponse(BuiltInQaAssistant.answer(message), "built-in-fallback");
    }

    private boolean isRealKeyConfigured() {
        return apiKey != null && !apiKey.isBlank() && !"demo-mode-no-key".equals(apiKey);
    }
}
