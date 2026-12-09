
package com.weather.WeatherToWear.controller;

import com.weather.WeatherToWear.service.ClosetService;
import com.weather.WeatherToWear.vo.MemberClothingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/closet")
@RequiredArgsConstructor
public class ClosetRestController {
    private final ClosetService closetService;

    @PostMapping
    public ResponseEntity<Void> insertClothing(@RequestBody MemberClothingVO memberClothingVO, @AuthenticationPrincipal Jwt jwt) {
        closetService.insertClothing(memberClothingVO, jwt.getSubject());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<MemberClothingVO>> getMyClothing(@RequestParam(defaultValue = "date") String sort, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(closetService.getMyClothing(jwt.getSubject(), sort));
    }

    @DeleteMapping("/{closetId}")
    public ResponseEntity<Void> deleteClothing(@PathVariable Long closetId, @AuthenticationPrincipal Jwt jwt) {
        closetService.deleteClothing(closetId, jwt.getSubject());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getMyClothingPage(@RequestParam(defaultValue = "date") String sort,
            @RequestParam(defaultValue = "1") int page,@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(closetService.getMyClothingPage(jwt.getSubject(), sort, page));
    }
}
