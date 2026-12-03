package dev.yarradevdays.github;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import io.micrometer.context.ContextExecutorService;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.yarradevdays.github.SyncResult.Mode;
import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.speaker.SpeakerRepository;

import org.springframework.stereotype.Service;

/**
 * Refreshes speaker name, company, bio, and avatar from GitHub.
 * One mode walks the list. The other gives each speaker a virtual thread.
 * Waiting on the network is most of the work, so the second mode is faster.
 */
@Service
public class GitHubSync {

	private static final Logger log = LoggerFactory.getLogger(GitHubSync.class);

	private final SpeakerRepository speakers;

	private final GitHubProfiles profiles;

	GitHubSync(SpeakerRepository speakers, GitHubProfiles profiles) {
		this.speakers = speakers;
		this.profiles = profiles;
	}

	public SyncResult refresh(Mode mode) {
		List<Speaker> onGitHub = speakers.findAll().stream().filter(speaker -> speaker.githubUsername() != null).toList();
		SyncStats stats = new SyncStats();
		long start = System.nanoTime();
		List<Outcome> outcomes = switch (mode) {
			case ONE_AT_A_TIME -> onGitHub.stream().map(speaker -> refresh(speaker, stats)).toList();
			case VIRTUAL_THREADS -> {
				List<Future<Outcome>> futures;
				try (ExecutorService executor = ContextExecutorService.wrap(Executors.newVirtualThreadPerTaskExecutor())) {
					futures = onGitHub.stream().map(speaker -> executor.submit(() -> refresh(speaker, stats))).toList();
				}
				yield futures.stream().map(Future::resultNow).toList();
			}
		};
		Duration took = Duration.ofNanos(System.nanoTime() - start);
		return new SyncResult(mode, onGitHub.size(), count(outcomes, Outcome.UPDATED), stats.calls() - onGitHub.size(),
				count(outcomes, Outcome.FAILED), took, stats.peak());
	}

	private Outcome refresh(Speaker speaker, SyncStats stats) {
		String username = Objects.requireNonNull(speaker.githubUsername());
		try {
			GitHubUser user = profiles.fetch(username, stats);
			String name = user.name();
			Speaker refreshed = new Speaker(speaker.id(), name == null ? speaker.name() : name, speaker.email(),
					speaker.jobTitle(), or(user.company(), speaker.company()), or(user.bio(), speaker.bio()), username,
					or(user.avatarUrl(), speaker.avatarUrl()));
			if (refreshed.equals(speaker)) {
				return Outcome.UNCHANGED;
			}
			speakers.save(refreshed);
			return Outcome.UPDATED;
		}
		catch (RuntimeException ex) {
			log.warn("Kept the old profile for {}: {}", username, ex.getMessage());
			return Outcome.FAILED;
		}
	}

	private static @Nullable String or(@Nullable String fresh, @Nullable String current) {
		return fresh == null ? current : fresh;
	}

	private static int count(List<Outcome> outcomes, Outcome outcome) {
		return (int) outcomes.stream().filter(item -> item == outcome).count();
	}

	private enum Outcome {

		UNCHANGED, UPDATED, FAILED

	}

}
