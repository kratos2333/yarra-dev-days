package dev.yarradevdays;

import org.springframework.boot.SpringApplication;

/** Test entry point: the app, plus a Postgres container instead of Compose. */
public class TestYarraDevDaysApplication {

	public static void main(String[] args) {
		SpringApplication.from(YarraDevDaysApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
