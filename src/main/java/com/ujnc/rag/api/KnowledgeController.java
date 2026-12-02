package com.ujnc.rag.api;

import com.ujnc.rag.service.KnowledgeService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
    private final KnowledgeService service;
    public KnowledgeController(KnowledgeService service) { this.service = service; }
    @PostMapping("/documents")
    public Map<String, Object> ingest(@RequestBody IngestRequest request) {
        int chunks = service.ingest(request.title(), request.text());
        return Map.of("status", "indexed", "title", request.title(), "chunksCreated", chunks);
    }
    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody AskRequest request) {
        return Map.of("answer", service.answer(request.question()));
    }
    public record IngestRequest(String title, String text) {}
    public record AskRequest(String question) {}
}