package com.malotocs.part2.controller;

//import org.springframework.ai.autoconfigure.openai.OpenAiChatProperties;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {
    private final OpenAiChatModel chatClient;
    @Autowired
    public AiTestController(OpenAiChatModel chatClient) {
        this.chatClient = chatClient;
    }
    @GetMapping("/test")
    public String testAi(@RequestParam(defaultValue = "hello")String message){
//        message =

        return chatClient.call(message);
    }

}
