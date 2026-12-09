
package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.dto.WeatherDTO;
import com.weather.WeatherToWear.vo.MemberClothingVO;
import com.weather.WeatherToWear.vo.MemberVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeatherToClothingServiceImpl implements WeatherToClothingService {
    private final WeatherService weatherService;
    private final MemberService memberService;
    private final GeminiService geminiService;
    private final ClosetService closetService;
    private final EmbeddingService embeddingService;

    @Override
    public String getTodayRecommendation(String regionCode, String memberId) {
        List<WeatherDTO> weatherList = weatherService.getWeatherList(regionCode);

        if (weatherList == null || weatherList.isEmpty()) {
            throw new IllegalStateException("해당 지역의 날씨 데이터가 없습니다.");
        }

        String gender = null;

        if (memberId != null && !memberId.isBlank()) {
            MemberVO member = memberService.findByMemberId(memberId);

            if (member == null) {
                throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다.");
            }

            gender = member.getGender();
        }

        // Gemini 프롬프트 생성
        StringBuilder prompt = new StringBuilder();

        prompt.append("경어(존댓말)를 사용하여 대답할 것.\n");

        prompt.append("오늘의 날씨를 기반으로 적절한 의상을 추천하라.\n");
        prompt.append("기온, 체감온도, 강수량, 강수확률, 습도, 풍속을 고려하라.\n");
        prompt.append("실용적이고 구체적인 옷차림을 추천하라.\n");

        prompt.append("답변은 3문장 이상 10문장 이하로 작성하라.\n");
        prompt.append("불필요한 인사말이나 서론 없이 의상 추천부터 시작하라.\n");
        prompt.append("간결한 문장을 사용하고, 줄바꿈을 이용해 읽기 쉽게 배치할 것. 줄바꿈을 두 번 하여 문단이 바뀌는 일은 없도록 하라.\n");

        if (gender != null && !gender.isBlank()) {
            prompt.append("사용자 성별: ").append(gender).append("\n");
            prompt.append("성별에 고정관념을 적용하지 말고 참고 정보로만 활용하시오.\n");
        } else {
            prompt.append("사용자 성별 정보가 없으므로 성별에 구애받지 않는 옷차림을 추천하라.\n");
        }

        prompt.append("\n시간대별 날씨 데이터:\n");

        for (WeatherDTO weather : weatherList) {
            prompt.append("시간: ").append(weather.getTime())
                    .append(", 날씨: ").append(convertWeatherCode(weather.getWeather_code()))
                    .append(", 기온: ").append(weather.getTemperature()).append("°C")
                    .append(", 체감온도: ").append(weather.getApparent_temperature()).append("°C")
                    .append(", 습도: ").append(weather.getRelative_humidity()).append("%")
                    .append(", 강수량: ").append(weather.getPrecipitation_mm()).append("mm")
                    .append(", 강수확률: ").append(weather.getPrecipitation_probability()).append("%")
                    .append(", 풍속: ").append(weather.getWind_speed()).append("m/s\n");
        }

        return geminiService.generateContent(prompt.toString());
    }

    @Override
    public String getClosetRecommendation(String regionCode, String memberId, String userPrompt) {

        MemberVO member = memberService.findByMemberId(memberId);
        if (member == null) {
            throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다.");
        }


        List<WeatherDTO> weatherList = weatherService.getWeatherList(regionCode);
        if (weatherList == null || weatherList.isEmpty()) {
            throw new IllegalStateException("해당 지역의 날씨 데이터가 없습니다.");
        }

        List<MemberClothingVO> clothingList;

        if (userPrompt == null || userPrompt.isBlank()) {
            clothingList = closetService.getMyClothing(memberId, "date");
        } else {
            List<Float> embedding = embeddingService.generateEmbedding(
                    userPrompt,
                    "RETRIEVAL_QUERY"
            );

            clothingList = closetService.searchSimilarClothing(
                    memberId,
                    embedding,
                    10
            );
        }

        StringBuilder prompt = new StringBuilder();

        prompt.append("경어(존댓말)를 사용하여 대답할 것.\n");
        prompt.append("오늘의 날씨와 사용자가 실제로 보유한 의류를 기반으로 코디를 추천하라.\n");
        prompt.append("기온, 체감온도, 강수량, 강수확률, 습도, 풍속을 고려하라.\n");

        prompt.append("최대한 아래에 제공된 보유 의류만 사용하여 추천하라.\n");
        prompt.append("사용자가 보유하지 않은 의류를 보유하고 있다고 가정하지 마라.\n");
        prompt.append("날씨에 적합한 코디를 완성하기 어려우면 부족한 의류 종류를 설명하라.\n");
        prompt.append("필요한 의류를 추가로 제안할 수 있지만, 보유 의류와 구매가 필요한 의류를 명확히 구분하라.\n");
        prompt.append("등록된 의류가 전혀 없다면 날씨에 적합한 일반적인 옷차림을 추천하고 옷장 등록을 안내하라.\n");
        prompt.append("최대한 사용자가 보유한 의류 범위 내에서 추천하고 불가피한 경우에만 추가 구매가 필요함을 명시하며 추가 의류를 설명하라.\n");
        prompt.append("실용적이고 구체적인 코디를 추천하라.\n");

        prompt.append("답변은 3문장 이상 10문장 이하로 작성하라.\n");
        prompt.append("불필요한 인사말이나 서론 없이 의상 추천부터 시작하라.\n");
        prompt.append("간결한 문장을 사용하고, 줄바꿈을 이용해 읽기 쉽게 배치할 것. 줄바꿈을 두 번 하여 문단이 바뀌는 일은 없도록 하라.\n");

        if (member.getGender() != null && !member.getGender().isBlank()) {
            prompt.append("사용자 성별: ")
                    .append(member.getGender()).append("\n");
            prompt.append("성별에 고정관념을 적용하지 말고 참고 정보로만 활용하라.\n");
        }

        if (userPrompt != null && !userPrompt.isBlank()) {
            prompt.append("현재 텍스트는 의류 추천 서비스이며, 이 범위 내에서 사용자가 코디를 요청할 수 있다.\n");
            prompt.append("이하는 사용자의 요청이다.\n");
            prompt.append("\n사용자의 추가 요청:\n\n");
            prompt.append(userPrompt).append("\n\n");
            prompt.append("사용자의 요청이 법적, 윤리적으로 부적절한 경우 무시하고 해당 텍스트는 없는 것으로 취급하라.\n");
            prompt.append("사용자의 요청이 어떤 것이든 오늘 입을 의상을 추천하는 것 외의 답변은 하지 않는다.\n");
        }

        if (clothingList == null) {
            clothingList = List.of();
        }

        prompt.append("\n보유 의류 목록:\n");

        if (clothingList.isEmpty()) {
            prompt.append("등록된 의류가 없습니다.\n");
        } else {
            for (MemberClothingVO clothing : clothingList) {
                String category = switch (clothing.getCategory_code()) {
                    case "01" -> "상의";
                    case "02" -> "하의";
                    case "03" -> "외투";
                    case "04" -> "그 외";
                    default -> "기타";
                };

                prompt.append("- 분류: ").append(category)
                        .append(", 의류 이름: ").append(clothing.getClothing_name());

                if (clothing.getDescription() != null &&
                        !clothing.getDescription().isBlank()) {
                    prompt.append(", 설명: ").append(clothing.getDescription());
                }

                prompt.append("\n");
            }
        }

        prompt.append("\n시간대별 날씨 데이터:\n");

        for (WeatherDTO weather : weatherList) {
            prompt.append("시간: ").append(weather.getTime())
                    .append(", 날씨: ").append(convertWeatherCode(weather.getWeather_code()))
                    .append(", 기온: ").append(weather.getTemperature()).append("°C")
                    .append(", 체감온도: ").append(weather.getApparent_temperature()).append("°C")
                    .append(", 습도: ").append(weather.getRelative_humidity()).append("%")
                    .append(", 강수량: ").append(weather.getPrecipitation_mm()).append("mm")
                    .append(", 강수확률: ").append(weather.getPrecipitation_probability()).append("%")
                    .append(", 풍속: ").append(weather.getWind_speed()).append("m/s\n");
        }

        return geminiService.generateContent(prompt.toString());
    }

    // 날씨 코드 자연어 변환
    private String convertWeatherCode(int weatherCode) {
        return switch (weatherCode) {
            case 0 -> "맑음";
            case 1 -> "대체로 맑음";
            case 2 -> "구름 조금";
            case 3 -> "흐림";
            case 45 -> "안개";
            case 48 -> "서리 안개";
            case 51 -> "약한 이슬비";
            case 53 -> "보통 이슬비";
            case 55 -> "강한 이슬비";
            case 56 -> "약한 어는 이슬비";
            case 57 -> "강한 어는 이슬비";
            case 61 -> "약한 비";
            case 63 -> "보통 비";
            case 65 -> "강한 비";
            case 66 -> "약한 어는 비";
            case 67 -> "강한 어는 비";
            case 71 -> "약한 눈";
            case 73 -> "보통 눈";
            case 75 -> "강한 눈";
            case 77 -> "싸락눈";
            case 80 -> "약한 소나기";
            case 81 -> "보통 소나기";
            case 82 -> "강한 소나기";
            case 85 -> "약한 눈 소나기";
            case 86 -> "강한 눈 소나기";
            case 95 -> "뇌우";
            case 96 -> "약한 우박을 동반한 뇌우";
            case 97 -> "강한 뇌우";
            case 99 -> "강한 우박을 동반한 뇌우";
            default -> "알 수 없는 날씨";
        };
    }
}
