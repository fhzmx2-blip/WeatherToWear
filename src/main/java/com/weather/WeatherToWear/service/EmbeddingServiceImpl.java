
package com.weather.WeatherToWear.service;

import com.google.genai.Client;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    private final Client geminiClient;

    private static final String MODEL = "gemini-embedding-001";
    private static final int DIMENSION = 3072;

    @Override
    public List<Float> generateEmbedding(String text, String taskType) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("임베딩할 텍스트가 비어 있습니다.");
        }

        if (!"RETRIEVAL_DOCUMENT".equals(taskType)
                && !"RETRIEVAL_QUERY".equals(taskType)) {
            throw new IllegalArgumentException("잘못된 임베딩 작업 유형입니다.");
        }

        try {
            EmbedContentConfig config = EmbedContentConfig.builder()
                    .taskType(taskType)
                    .outputDimensionality(DIMENSION)
                    .build();

            EmbedContentResponse response =
                    geminiClient.models.embedContent(MODEL, text, config);

            List<Float> embedding = response.embeddings()
                    .filter(list -> !list.isEmpty())
                    .map(list -> list.get(0))
                    .flatMap(ContentEmbedding::values)
                    .orElseThrow(() ->
                            new IllegalStateException("임베딩 결과가 비어 있습니다."));

            if (embedding.size() != DIMENSION) {
                throw new IllegalStateException(
                        "임베딩 차원이 올바르지 않습니다."
                );
            }

            return embedding;

        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "Gemini 임베딩 API 호출에 실패했습니다.", e
            );
        }
    }
}
