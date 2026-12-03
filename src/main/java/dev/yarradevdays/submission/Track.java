package dev.yarradevdays.submission;

public enum Track {

	SPRING("Spring", "Spring Boot 4, Framework 7, data, security, and running it in production."),
	JAVA("Java", "The language and the JVM: virtual threads, records, null safety, and performance."),
	AI("AI", "Spring AI, tools, and building carefully with coding agents.");

	private final String label;

	private final String blurb;

	Track(String label, String blurb) {
		this.label = label;
		this.blurb = blurb;
	}

	public String label() {
		return label;
	}

	public String blurb() {
		return blurb;
	}

	public String css() {
		return name().toLowerCase();
	}

}
