package com.fitness.aiservice.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {
    Client client= new Client();
    public String generateResponse(String prompt){
        GenerateContentResponse response=
                client.models.generateContent(
                        "gemini-3-flash-preview",
                        prompt,
                        null
                );
        return response.text();
    }
}
