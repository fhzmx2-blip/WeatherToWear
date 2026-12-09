package com.weather.WeatherToWear.service;

import java.util.List;

public interface EmbeddingService {
    List<Float> generateEmbedding(String text, String taskType);
}