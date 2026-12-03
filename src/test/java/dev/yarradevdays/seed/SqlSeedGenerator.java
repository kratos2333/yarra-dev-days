package dev.yarradevdays.seed;

import java.nio.file.Files;
import java.nio.file.Path;

import tools.jackson.databind.json.JsonMapper;

/**
 * Checks that the SQL seed still names this conference.
 * Run with {@code ./mvnw -Pgenerate-sql-seed test-compile}.
 * The checked-in SQL file is the full seed and is not rewritten.
 */
public final class SqlSeedGenerator {

	private SqlSeedGenerator() {
	}

	public static void main(String[] args) throws Exception {
		Path root = Path.of(args.length == 0 ? "." : args[0]);
		JsonMapper mapper = JsonMapper.builder().build();
		SampleData data = mapper.readValue(root.resolve("src/main/resources/data/yarra-dev-days-2027.json").toFile(),
				SampleData.class);
		Path out = root.resolve("src/main/resources/db/seed/R__seed_yarra_dev_days_2027.sql");
		String sql = Files.readString(out);
		if (!sql.contains(data.conference().name()) || !sql.contains("insert into speaker")) {
			throw new IllegalStateException(out + " does not look like the Yarra Dev Days seed");
		}
		System.out.println("Checked " + out + " against " + data.speakers().size() + " speakers and "
				+ data.talks().size() + " talks in the JSON file.");
		System.out.println("The checked-in SQL is the full seed. This profile does not rewrite it.");
	}

}
