package com.bald.langchain4jai.service;

public interface ChatService {
    public void streamChat(String message);

    public String chat(String message);

    public void chatWithSystemPrompt(String message);

}
