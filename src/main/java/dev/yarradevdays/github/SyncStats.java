package dev.yarradevdays.github;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/** Counts calls and the highest number in flight during one refresh. */
final class SyncStats {

	private final AtomicInteger calls = new AtomicInteger();

	private final AtomicInteger inFlight = new AtomicInteger();

	private final AtomicInteger peak = new AtomicInteger();

	<T> T call(Supplier<T> action) {
		calls.incrementAndGet();
		peak.accumulateAndGet(inFlight.incrementAndGet(), Math::max);
		try {
			return action.get();
		}
		finally {
			inFlight.decrementAndGet();
		}
	}

	int calls() {
		return calls.get();
	}

	int peak() {
		return peak.get();
	}

}
