package dev.yarradevdays.api;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** A hard-coded schedule, before Postgres exists. */
@RestController
@RequestMapping("/api")
class SchedulePreviewController {

	@GetMapping("/schedule")
	Map<String, Object> schedule() {
		return Map.of("conference", "Yarra Dev Days 2027", "sessions", List.of(
				new Session("Two Currents: a calm platform on Spring Boot 4", "Harper Quinn", "Wharf Hall",
						"2027-11-17T09:30:00+11:00")));
	}

	record Session(String title, String speaker, String room, String startsAt) {
	}

}
