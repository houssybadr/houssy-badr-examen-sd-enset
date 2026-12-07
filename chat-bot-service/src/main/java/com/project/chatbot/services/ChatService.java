package com.project.chatbot.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private static final String INSTRUCTIONS = """
            Tu es un assistant bancaire de consultation. Réponds en français.
            Pour toute question sur les bénéficiaires ou les virements, consulte les outils MCP disponibles.
            Appuie les réponses sur leurs résultats et indique quand une information manque.
            Si une modification est demandée, indique que tu peux uniquement consulter les données.
            """;

    private final ChatClient client;

    public ChatService(ChatClient.Builder builder, ToolCallbackProvider tools) {
        this.client = builder.defaultSystem(INSTRUCTIONS).defaultToolCallbacks(tools).build();
    }

    public String answer(String message) {
        return client.prompt().user(message).call().content();
    }
}
