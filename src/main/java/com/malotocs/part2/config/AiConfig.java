package com.malotocs.part2.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.api.OpenAiImageApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    @Value("${spring.ai.openai.api-key}")
    private String openAiApiKey;
    @Bean
    public ChatClient chatClient(OpenAiChatModel model){
        return ChatClient.builder(model).build();
    }

    // 2. ImageClient 빈을 직접 생성하여 IoC 컨테이너에 등록합니다.
//    @Bean
//    public OpenAiImageApi openAiImageClient() {
//        // RestTemplate (HTTP 통신에 사용)을 사용하거나 WebClient를 사용할 수 있습니다.
//        // Spring AI는 내부적으로 OpenAiImageClient를 구성할 때 RestClient를 사용합니다.
//
//        return new OpenAiImageModel();

        // *참고*: 더 복잡한 설정이 필요하다면 아래와 같이 RestTemplate을 전달해야 할 수도 있습니다.
        /*
        return new OpenAiImageClient(
            new RestTemplate(), // HTTP 클라이언트
            new OpenAiImageOptions() // 기본 옵션
        );
        */
}
