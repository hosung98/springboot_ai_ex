package com.example.demo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private static final String MODEL_NAME = "qwen3:8b";

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem("당신은 친절하고 간결하게 답하는 한국어 백엔드 개발 어시스턴트입니다.")
                .build();
    }

    public record ChatRequest(String prompt) {
    }

    public record ChatResponse(String model, String answer) {
    }

    public record FileChatResponse(String fileName, long size, String model, String answer) {
    }

    @PostMapping(
            value = "/chat",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String content = chatClient.prompt()
                .user(request.prompt())
                .call()
                .content();
        return new ChatResponse(MODEL_NAME, content);
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public FileChatResponse chatWithFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "첨부된 파일 내용을 요약하고 핵심을 알려줘.") String prompt)
            throws IOException {

        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown";
        String fileContent = new String(file.getBytes(), StandardCharsets.UTF_8);
        String combinedPrompt = """
                요청: %s

                [첨부 파일명: %s]
                %s
                """.formatted(prompt, fileName, fileContent);

        String answer = chatClient.prompt()
                .user(combinedPrompt)
                .call()
                .content();

        return new FileChatResponse(fileName, file.getSize(), MODEL_NAME, answer);
    }
}