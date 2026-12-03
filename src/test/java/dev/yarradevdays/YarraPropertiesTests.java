package dev.yarradevdays;

import java.util.List;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class YarraPropertiesTests {

	private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	void zeroSubmissionsPerSpeakerIsRejected() {
		var properties = new YarraProperties(new YarraProperties.Cfp(0, 7),
				List.of(new YarraProperties.Room("Wharf Hall", 1200)), null);
		assertThat(validator.validate(properties)).isNotEmpty();
	}

	@Test
	void aRoomNeedsAPositiveCapacity() {
		var properties = new YarraProperties(new YarraProperties.Cfp(3, 7),
				List.of(new YarraProperties.Room("Lantern", 0)), null);
		assertThat(validator.validate(properties)).isNotEmpty();
	}

	@Test
	void theDemoRoomsAreValid() {
		var properties = new YarraProperties(new YarraProperties.Cfp(3, 7), List.of(
				new YarraProperties.Room("Wharf Hall", 1200),
				new YarraProperties.Room("Lantern", 400),
				new YarraProperties.Room("Tramway", 250)), null);
		assertThat(validator.validate(properties)).isEmpty();
		assertThat(properties.rooms().getFirst().seatsLabel()).isEqualTo("1,200 seats");
	}

}
