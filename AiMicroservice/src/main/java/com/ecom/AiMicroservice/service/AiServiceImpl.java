package com.ecom.AiMicroservice.service;

import com.openai.client.OpenAIClient;
import com.openai.models.ChatModel;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseOutputText;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final OpenAIClient openAIClient;

    @Override
    public String chat(String message) {

        ResponseCreateParams params =
                ResponseCreateParams.builder()
                        .model(ChatModel.GPT_4O)
                        .input(message)
                        .build();

        Response response =
                openAIClient
                        .responses()
                        .create(params);

        return response.output()
                .stream()
                .flatMap(output -> output.message().stream())
                .flatMap(messageOutput -> messageOutput.content().stream())
                .flatMap(content -> content.outputText().stream())
                .map(ResponseOutputText::text)
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("No response received from OpenAI")
                );
    }
}