package dev.akatriggered.g1ax.promo;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Fetches the author's Modrinth project catalogue for the G1axMods tab.
 * One async fetch per session, off-thread, cached; the UI polls
 * {@link #projects()} and shows a loading state until it fills.
 */
public final class ModrinthCatalog implements Service {

    private static final Logger LOGGER = LoggerFactory.getLogger("G1ax/Modrinth");
    private static final String API = "https://api.modrinth.com/v2/user/tech.anupam/projects";

    public record Project(String title, String description, String slug, int downloads) {
        public String url() {
            return "https://modrinth.com/project/" + slug;
        }
    }

    private final AtomicReference<List<Project>> projects = new AtomicReference<>();
    private final AtomicBoolean fetching = new AtomicBoolean();
    private volatile boolean failed;

    @Override
    public String name() {
        return "modrinth-catalog";
    }

    @Override
    public void init(ServiceRegistry registry) {
        // Lazy: fetched on first menu open, not at boot.
    }

    /** Cached projects, or null while loading (kicks off the fetch). */
    public List<Project> projects() {
        List<Project> cached = projects.get();
        if (cached != null) {
            return cached;
        }
        fetchAsync();
        return null;
    }

    public boolean hasFailed() {
        return failed;
    }

    private void fetchAsync() {
        if (!fetching.compareAndSet(false, true)) {
            return;
        }
        Thread thread = new Thread(() -> {
            try {
                HttpClient client = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(8))
                        .build();
                HttpRequest request = HttpRequest.newBuilder(URI.create(API))
                        .header("User-Agent", "g1axclientsidemod/0.1.0 (anupambuilds.store)")
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();
                String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
                JsonArray array = JsonParser.parseString(body).getAsJsonArray();
                List<Project> list = new ArrayList<>();
                for (var element : array) {
                    JsonObject obj = element.getAsJsonObject();
                    list.add(new Project(
                            obj.get("title").getAsString(),
                            obj.has("description") ? obj.get("description").getAsString() : "",
                            obj.get("slug").getAsString(),
                            obj.has("downloads") ? obj.get("downloads").getAsInt() : 0));
                }
                // Most downloaded first — best foot forward.
                list.sort((a, b) -> Integer.compare(b.downloads(), a.downloads()));
                projects.set(Collections.unmodifiableList(list));
                LOGGER.info("Loaded {} Modrinth projects.", list.size());
            } catch (Exception e) {
                failed = true;
                LOGGER.warn("Modrinth catalogue fetch failed: {}", e.toString());
            }
        }, "g1ax-modrinth-fetch");
        thread.setDaemon(true);
        thread.start();
    }
}
