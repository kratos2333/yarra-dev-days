package dev.yarradevdays.ask;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/** Chat client with a system prompt, schedule tools, memory, and the on-topic guard. */
@Service
class DeskAssistant {

	static final String NO_KEY = "missing";

	/** Placeholder keys that mean the desk is not connected to a model. */
	private static boolean configured(String apiKey) {
		return apiKey != null && !apiKey.isBlank() && !NO_KEY.equals(apiKey) && !"sk-test-not-real".equals(apiKey);
	}

	private static final Logger log = LoggerFactory.getLogger(DeskAssistant.class);

	private final ChatClient chat;

	private final ChatMemory memory;

	private final boolean hasKey;

	DeskAssistant(ChatClient.Builder builder, ChatMemory memory, ConferenceGuide guide, OnTopicGuard onTopic,
			@Value("classpath:prompts/ask-the-desk.md") Resource systemPrompt,
			@Value("${spring.ai.openai.api-key}") String apiKey) {
		this.chat = builder.defaultSystem(systemPrompt)
			.defaultTools(guide)
			.defaultAdvisors(onTopic, MessageChatMemoryAdvisor.builder(memory).build())
			.build();
		this.memory = memory;
		this.hasKey = configured(apiKey);
	}

	Answer ask(String conversationId, String question) {
		if (!hasKey) {
			return new Answer("Ask the Desk is not set up yet. Set OPENAI_API_KEY and restart the app.", false);
		}
		try {
			String answer = chat.prompt()
				.user(question)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
				.call()
				.content();
			return answer == null || answer.isBlank()
					? new Answer("I don't have an answer for that. Try asking another way.", true)
					: new Answer(answer.strip(), true);
		}
		catch (RuntimeException ex) {
			log.warn("Ask the Desk could not answer: {}", ex.getMessage());
			return new Answer("I can't answer right now. Please try again in a minute.", false);
		}
	}

	void forget(String conversationId) {
		memory.clear(conversationId);
	}

	record Answer(String text, boolean answered) {
	}

}
