package com.khoahd19.ram.controller;

import com.khoahd19.ram.dto.AiQueryRequest;
import com.khoahd19.ram.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ai")
@Tag(name = "AI Assistant")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/recommendation")
    @Operation(summary = "AI resource recommendation from a natural language query",
            description = "Example: 'Tìm Java Developer còn tối thiểu 50% available.'")
    public Map<String, Object> recommend(@Valid @RequestBody AiQueryRequest request) {
        return aiService.recommendResources(request.query());
    }

    @PostMapping("/risk-detection")
    @Operation(summary = "AI risk detection for upcoming resource demand",
            description = "Example: 'Sprint tới cần thêm 2 Java Developer.'")
    public Map<String, Object> detectRisk(@Valid @RequestBody AiQueryRequest request) {
        return aiService.detectRisk(request.query());
    }
}
