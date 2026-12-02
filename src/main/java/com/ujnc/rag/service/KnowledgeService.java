package com.ujnc.rag.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class KnowledgeService {
    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    public KnowledgeService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }
    public int ingest(String title, String text) {
        if (title == null || title.isBlank() || text == null || text.isBlank()) throw new IllegalArgumentException("title and text are required");
        List<Document> chunks = new ArrayList<>();
        int chunkSize = 900;
        for (int start = 0; start < text.length(); start += chunkSize) {
            String part = text.substring(start, Math.min(text.length(), start + chunkSize));
            chunks.add(new Document(part, Map.of("title", title, "chunk", chunks.size())));
        }
        vectorStore.add(chunks);
        return chunks.size();
    }
    public String answer(String question) {
        if (question == null || question.isBlank()) throw new IllegalArgumentException("question is required");
        List<Document> matches = vectorStore.similaritySearch(SearchRequest.builder().query(question).topK(4).build());
        if (matches == null || matches.isEmpty()) return "I could not find relevant information in the indexed knowledge base.";
        String context = matches.stream().map(Document::getText).filter(Objects::nonNull).reduce("", (a,b) -> a + "\n---\n" + b);
        return chatClient.prompt().system("Answer only from the supplied context. If the answer is not present, say you do not know. Do not invent company policies or facts.")
                .user("Context:\n" + context + "\n\nQuestion: " + question).call().content();
    }
}