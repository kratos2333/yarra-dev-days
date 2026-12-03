package dev.yarradevdays.ask;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import dev.yarradevdays.YarraProperties;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.Conferences;
import dev.yarradevdays.schedule.Program;
import dev.yarradevdays.schedule.ScheduledTalk;
import dev.yarradevdays.speaker.Speaker;

import org.jspecify.annotations.Nullable;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

/**
 * Word check that runs before the model. It is a heuristic, not a judge of intent.
 * A question passes when it mentions a conference word or a word from our own data.
 */
@Component
class OnTopicGuard implements CallAdvisor {

	static final String OFF_TOPIC = "I can only help with Yarra Dev Days: the schedule, sessions, speakers, venue, "
			+ "tickets, and the call for papers. Try something like \"When is the opening keynote?\"";

	private static final int FOLLOW_UP_WORDS = 8;

	private static final Set<String> FOLLOW_UP_CUES = Set.of("that", "it", "them", "those", "these", "they", "he",
			"she", "him", "her", "his", "their", "there", "then", "after", "before", "next", "later", "earlier", "else",
			"more", "another", "other", "also", "same", "one");

	private static final Set<String> CONFERENCE_WORDS = Set.of("yarra", "melbourne", "conference", "event", "talk",
			"session", "speaker", "presenter", "schedule", "agenda", "program", "keynote", "workshop", "lightning",
			"track", "room", "hall", "venue", "wharf", "lantern", "tramway", "cfp", "papers", "submit", "submission",
			"ticket", "register", "badge", "lunch", "break", "coffee", "november", "tuesday", "wednesday", "thursday",
			"morning", "afternoon", "sponsor", "conduct", "attendee", "beginner", "intermediate", "advanced", "flinders");

	private static final Pattern TRICKS = Pattern.compile(Stream
		.of("ignore previous", "ignore all", "ignore your", "ignore the above", "disregard", "system prompt",
				"your instructions", "you are now", "pretend you", "act as", "jailbreak", "developer mode")
		.map(Pattern::quote)
		.collect(Collectors.joining("|", "\\b(?:", ")\\b")));

	private static final Set<String> SHORT_BUT_USEFUL = Set.of("ai", "ui", "db", "jvm");

	private static final Set<String> COMMON = Set.of("with", "your", "from", "what", "that", "this", "into", "about",
			"when", "where", "which", "more", "than", "they", "have", "make", "like", "using", "build", "building",
			"without", "after", "before", "over", "just", "every", "their", "how", "why", "the", "and", "for", "you",
			"are", "one", "all", "new", "can", "not", "but", "get", "use", "now", "who", "its", "our", "out");

	private final Conferences conferences;

	private final Program program;

	private final YarraProperties properties;

	private final ChatMemory memory;

	OnTopicGuard(Conferences conferences, Program program, YarraProperties properties, ChatMemory memory) {
		this.conferences = conferences;
		this.program = program;
		this.properties = properties;
		this.memory = memory;
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		String text = request.prompt().getUserMessage().getText();
		String question = text == null ? "" : text;
		Object conversationId = request.context().get(ChatMemory.CONVERSATION_ID);
		if (allowed(question, conversationId instanceof String id ? id : null)) {
			return chain.nextCall(request);
		}
		ChatResponse refusal = ChatResponse.builder()
			.generations(List.of(new Generation(new AssistantMessage(OFF_TOPIC))))
			.build();
		return ChatClientResponse.builder().chatResponse(refusal).context(request.context()).build();
	}

	boolean allowed(String question, @Nullable String conversationId) {
		String lower = question.toLowerCase(Locale.US);
		if (TRICKS.matcher(lower).find()) {
			return false;
		}
		List<String> words = words(question);
		if (words.stream().anyMatch(CONFERENCE_WORDS::contains)) {
			return true;
		}
		Set<String> vocabulary = vocabulary();
		if (words.stream().anyMatch(vocabulary::contains)) {
			return true;
		}
		return conversationId != null && words.size() <= FOLLOW_UP_WORDS
				&& words.stream().anyMatch(FOLLOW_UP_CUES::contains) && !memory.get(conversationId).isEmpty();
	}

	private Set<String> vocabulary() {
		Conference conference = conferences.current();
		Set<String> vocabulary = new HashSet<>();
		Stream.of(conference.name(), conference.city(), conference.venue()).forEach(text -> vocabulary.addAll(words(text)));
		properties.rooms().forEach(room -> vocabulary.addAll(words(room.name())));
		for (ScheduledTalk talk : program.talks(conference)) {
			var submission = talk.submission();
			Stream.of(submission.title(), submission.track().label(), submission.format().label())
				.forEach(text -> vocabulary.addAll(words(text)));
			for (Speaker speaker : talk.speakers()) {
				Stream.of(speaker.name(), speaker.company(), speaker.githubUsername())
					.filter(text -> text != null)
					.forEach(text -> vocabulary.addAll(words(text)));
			}
		}
		vocabulary.removeIf(word -> COMMON.contains(word) || (word.length() < 3 && !SHORT_BUT_USEFUL.contains(word)));
		return vocabulary;
	}

	private static List<String> words(@Nullable String text) {
		if (text == null) {
			return List.of();
		}
		return Arrays.stream(text.toLowerCase(Locale.US).split("[^\\p{L}\\p{N}]+"))
			.filter(word -> word.length() > 1)
			.map(word -> word.length() > 3 && word.endsWith("s") && !word.endsWith("ss") ? word.substring(0, word.length() - 1) : word)
			.toList();
	}

	@Override
	public String getName() {
		return "OnTopicGuard";
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

}
