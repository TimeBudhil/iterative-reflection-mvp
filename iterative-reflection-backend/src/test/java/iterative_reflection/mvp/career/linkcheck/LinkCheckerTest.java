package iterative_reflection.mvp.career.linkcheck;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** R43.1, D120: how one link is classified. Runs in CI against a local server, never the internet. */
class LinkCheckerTest {

	HttpServer server;

	String base;

	LinkChecker checker;

	@BeforeEach
	void start() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/ok", x -> reply(x, 200));
		server.createContext("/gone", x -> reply(x, 404));
		server.createContext("/blocked", x -> reply(x, 403));
		server.createContext("/throttled", x -> reply(x, 429));
		server.createContext("/boom", x -> reply(x, 500));
		server.createContext("/moved", x -> {
			x.getResponseHeaders().add("Location", "/ok");
			reply(x, 302);
		});
		server.createContext("/head-refused", x -> reply(x, x.getRequestMethod().equals("HEAD") ? 405 : 200));
		server.createContext("/ua", x -> reply(x, x.getRequestHeaders().getFirst("User-Agent").contains("Mozilla") ? 403 : 200));
		server.start();
		base = "http://127.0.0.1:" + server.getAddress().getPort();
		checker = new LinkChecker(Set.of("127.0.0.1"));
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	static void reply(com.sun.net.httpserver.HttpExchange x, int status) throws java.io.IOException {
		x.sendResponseHeaders(status, -1);
		x.close();
	}

	@Test
	void aLinkThatAnswersIsOk() {
		assertThat(checker.check("EXTERNAL_LINK", base + "/ok").status()).isEqualTo(LinkChecker.Status.OK);
	}

	@Test
	void redirectsAreFollowed() {
		assertThat(checker.check("EXTERNAL_LINK", base + "/moved").status()).isEqualTo(LinkChecker.Status.OK);
	}

	@Test
	void notFoundAndServerErrorsAreDead() {
		assertThat(checker.check("EXTERNAL_LINK", base + "/gone").status()).isEqualTo(LinkChecker.Status.DEAD);
		assertThat(checker.check("EXTERNAL_LINK", base + "/boom").status()).isEqualTo(LinkChecker.Status.DEAD);
		assertThat(checker.check("EXTERNAL_LINK", "http://127.0.0.1:1/nothing").status()).isEqualTo(LinkChecker.Status.DEAD);
	}

	@Test
	void aSiteThatBlocksScriptsIsUncheckedNotOkAndNotDead() {
		assertThat(checker.check("EXTERNAL_LINK", base + "/blocked").status()).isEqualTo(LinkChecker.Status.BLOCKED);
		assertThat(checker.check("EXTERNAL_LINK", base + "/throttled").status()).isEqualTo(LinkChecker.Status.BLOCKED);
	}

	@Test
	void aServerThatRefusesHeadIsRetriedWithGet() {
		assertThat(checker.check("EXTERNAL_LINK", base + "/head-refused").status()).isEqualTo(LinkChecker.Status.OK);
	}

	@Test
	void theClientNeverPresentsAsABrowser() {
		assertThat(LinkChecker.USER_AGENT).doesNotContain("Mozilla").contains("link-check");
		assertThat(checker.check("EXTERNAL_LINK", base + "/ua").status()).isEqualTo(LinkChecker.Status.OK);
	}

	@Test
	void anEmbedOnAHostOutsideTheAllowlistIsNotAllowlistedAndNeverOpened() {
		var other = new LinkChecker(Set.of("player.vimeo.com"));
		assertThat(other.check("VIDEO_EMBED", base + "/ok").status()).isEqualTo(LinkChecker.Status.NOT_ALLOWLISTED);
	}

	@Test
	void anExternalLinkIsNotHeldToTheEmbedAllowlist() {
		var other = new LinkChecker(Set.of("player.vimeo.com"));
		assertThat(other.check("EXTERNAL_LINK", base + "/ok").status()).isEqualTo(LinkChecker.Status.OK);
	}

	@Test
	void aYoutubeEmbedIsCheckedThroughItsWatchOembedUrl() {
		assertThat(LinkChecker.openUrl("VIDEO_EMBED", "https://www.youtube.com/embed/abc_123-XYZ"))
				.isEqualTo("https://www.youtube.com/oembed?format=json&url=https%3A%2F%2Fwww.youtube.com%2Fwatch%3Fv%3Dabc_123-XYZ");
		assertThat(LinkChecker.openUrl("VIDEO_EMBED", "https://player.vimeo.com/video/1")).isEqualTo("https://player.vimeo.com/video/1");
	}

}
