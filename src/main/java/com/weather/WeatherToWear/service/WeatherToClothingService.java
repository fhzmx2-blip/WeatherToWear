package com.weather.WeatherToWear.service;

public interface WeatherToClothingService {
    String getTodayRecommendation(String regionCode, String memberId);
    String getClosetRecommendation(String regionCode, String memberId, String userPrompt);
}