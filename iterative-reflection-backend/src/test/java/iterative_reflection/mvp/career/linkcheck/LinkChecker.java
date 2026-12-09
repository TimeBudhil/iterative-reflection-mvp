package iterative_reflection.mvp.career.linkcheck;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opens one stored link and classifies it (R43.1, D120). Honest about itself: a generic client identity, no browser
 * User-Agent, no retries to get past a site's bot blocking. A site that refuses scripted requests is reported as
 * BLOCKED (unchecked), never as OK.
 */
final class LinkChecker {

	static final String USER_AGENT = "iterative-reflection-link-check/1.0 (manual content check; contact via project repo)";

	enum Status { OK, DEAD, NOT_ALLOWLISTED, BLOCKED }

	record Result(Status status, String detail) {
	}

	private static final Pattern YOUTUBE_EMBED = Pattern.compile("^https://(?:www\\.)?youtube(?:-nocookie)?\\.com/embed/([\\w-]+)");

	private final Set<String> embedHosts;

	private final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
			.connectTimeout(Duration.ofSeconds(15)).build();

	LinkChecker(Set<String> embedHosts) {
		this.embedHosts = embedHosts;
	}

	Result check(String type, String url) {
		boolean embed = type.equals("VIDEO_EMBED") || type.equals("AUDIO_EMBED");
		URI uri;
		try {
			uri = URI.create(url);
		}
		catch (IllegalArgumentException e) {
			return new Result(Status.DEAD, "malformed url");
		}
		if (embed && (uri.getHost() == null || !embedHosts.contains(uri.getHost().toLowerCase(Locale.ROOT)))) {
			return new Result(Status.NOT_ALLOWLISTED, "embed host " + uri.getHost());
		}
		String target = openUrl(type, url);
		try {
			int status = send("HEAD", target);
			if (status == 405 || status == 501 || status == 403 || status == 404) {
				status = send("GET", target);
			}
			if (status >= 200 && status < 400) {
				return new Result(Status.OK, "HTTP " + status);
			}
			if (status == 401 || status == 403 || status == 429 || status == 999) {
				return new Result(Status.BLOCKED, "HTTP " + status);
			}
			return new Result(Status.DEAD, "HTTP " + status);
		}
		catch (IOException e) {
			return new Result(Status.DEAD, e.getClass().getSimpleName() + ": " + e.getMessage());
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return new Result(Status.DEAD, "interrupted");
		}
	}

	/** A YouTube embed is not a page that errors when the video is gone, so ask its oEmbed endpoint about the watch url. */
	static String openUrl(String type, String url) {
		Matcher m = YOUTUBE_EMBED.matcher(url);
		if (type.equals("VIDEO_EMBED") && m.find()) {
			return "https://www.youtube.com/oembed?format=json&url="
					+ URLEncoder.encode("https://www.youtube.com/watch?v=" + m.group(1), StandardCharsets.UTF_8);
		}
		return url;
	}

	private int send(String method, String url) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20))
				.header("User-Agent", USER_AGENT).method(method, HttpRequest.BodyPublishers.noBody()).build();
		return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
	}

}
