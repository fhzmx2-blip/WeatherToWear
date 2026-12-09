
package com.weather.WeatherToWear.controller;

import com.weather.WeatherToWear.service.WeatherToClothingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class WeatherToClothingRestController {
    private final WeatherToClothingService weatherToClothingService;

    @GetMapping("/weather")
    public ResponseEntity<String> getTodayRecommendation(@RequestParam String regionCode,@AuthenticationPrincipal Jwt jwt) {
        String memberId = (jwt != null) ? jwt.getSubject() : null;
        String recommendation =
                weatherToClothingService.getTodayRecommendation(regionCode, memberId);

        return ResponseEntity.ok(recommendation);
    }

    @GetMapping("/closet")
    public ResponseEntity<String> getClosetRecommendation(@RequestParam String regionCode,
            @RequestParam(required = false) String userPrompt,@AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) {
            return ResponseEntity.status(401).build();
        }

        String memberId = jwt.getSubject();

        String recommendation =
                weatherToClothingService.getClosetRecommendation(
                        regionCode, memberId, userPrompt
                );

        return ResponseEntity.ok(recommendation);
    }
}
