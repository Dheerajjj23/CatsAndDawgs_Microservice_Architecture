package com.ecom.AiMicroservice.controller;

import com.ecom.AiMicroservice.dao.ChatRequestDAO;
import com.ecom.AiMicroservice.dao.ChatResponseDAO;
import com.ecom.AiMicroservice.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponseDAO> chat(
            @RequestBody @Valid ChatRequestDAO request) {

        String response =
                aiService.chat(request.getMessage());

        return ResponseEntity.ok(
                new ChatResponseDAO(response)
        );
    }
}