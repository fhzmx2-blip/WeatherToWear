package com.weather.WeatherToWear.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeminiServiceImpl implements GeminiService {

    private final Client geminiClient;

    @Value("${gemini.model}")
    private String model;

    @Override
    public String generateContent(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("프롬프트가 비어 있습니다.");
        }

        try {
            GenerateContentResponse response =
                    geminiClient.models.generateContent(
                            model,
                            prompt,
                            null
                    );

            String result = response.text();

            if (result == null || result.isBlank()) {
                throw new IllegalStateException("Gemini가 응답을 생성하지 못했습니다.");
            }

            return result;

        } catch (RuntimeException e) {
            throw new IllegalStateException("Gemini API 호출에 실패했습니다.", e);
        }
    }
}
