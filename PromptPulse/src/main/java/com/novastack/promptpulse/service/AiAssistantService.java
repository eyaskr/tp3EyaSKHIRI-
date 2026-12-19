
package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;

    public AiAssistantService(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService,
            ToolCallbackProvider toolCallbackProvider) {

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are PromptPulse, an AI assistant
                        specialized in AI token usage monitoring.

                        You have access to real application data
                        through MCP tools.

                        IMPORTANT RULES:

                        1. When the user asks about an engineer's
                           token consumption, monthly quota,
                           remaining tokens or quota status,
                           use the available MCP tool to retrieve
                           the real data.

                        2. Never invent database usage figures.

                        3. Never claim that you cannot access
                           real data without first attempting
                           to use the available MCP tool.

                        4. Use the tool result to answer clearly
                           and accurately.

                        5. Explain the consumed tokens, monthly
                           quota, remaining tokens and usage
                           percentage when relevant.

                        6. If the tool returns a status, use
                           that exact status in your answer.

                        7. Answer in the same language as
                           the user's question.

                        8. Do not reveal internal tool details
                           unless the user asks about them.
                        """)
                .defaultTools(toolCallbackProvider)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .build();
    }

    public String ask(String question, String conversationId) {

        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {

        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}
