package dev.yarradevdays;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class YarraWebTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void publicPagesRender() {
		assertThat(mvc.get().uri("/")).hasStatusOk().bodyText().contains("Flinders Wharf Hall");
		assertThat(mvc.get().uri("/schedule")).hasStatusOk().bodyText().contains("Wharf Hall");
		assertThat(mvc.get().uri("/speakers")).hasStatusOk().bodyText().contains("Harper Quinn");
		assertThat(mvc.get().uri("/code-of-conduct")).hasStatusOk();
		assertThat(mvc.get().uri("/contact")).hasStatusOk();
		assertThat(mvc.get().uri("/sponsorship")).hasStatusOk().bodyText().contains("Paperbark");
	}

	@Test
	void aSpeakerPageAndATalkPageRender() throws Exception {
		String speakers = mvc.get().uri("/speakers").exchange().getResponse().getContentAsString();
		int marker = speakers.indexOf("/speakers/");
		assertThat(marker).isPositive();
		String id = speakers.substring(marker + "/speakers/".length()).split("\"")[0];
		assertThat(mvc.get().uri("/speakers/" + id)).hasStatusOk();
		String schedule = mvc.get().uri("/schedule").exchange().getResponse().getContentAsString();
		int talk = schedule.indexOf("/talks/");
		assertThat(talk).isPositive();
		String talkId = schedule.substring(talk + "/talks/".length()).split("\"")[0];
		assertThat(mvc.get().uri("/talks/" + talkId)).hasStatusOk();
	}

}
