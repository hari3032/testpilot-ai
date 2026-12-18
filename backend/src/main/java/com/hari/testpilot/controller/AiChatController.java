package com.hari.testpilot.controller;

import com.hari.testpilot.dto.ChatDto;
import com.hari.testpilot.service.AiChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiChatService service;
    public AiChatController(AiChatService service) { this.service = service; }

    @PostMapping("/chat")
    public ChatDto.ChatResponse chat(@Valid @RequestBody ChatDto request) {
        return service.chat(request.message());
    }
}
