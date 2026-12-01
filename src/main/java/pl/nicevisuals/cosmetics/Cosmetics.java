package pl.nicevisuals.cosmetics;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Own choice (config/leaf-cosmetics.json) and other players' choices from Leaf Cloud. */
public final class Cosmetics {
    public static final String[] CAPES = {"none", "leaf", "night", "ember", "xmas", "aurora", "galaxy", "snow"};
    public static final String[] HATS = {"none", "crown", "cap", "santa", "antlers"};
    public static final String[] WINGS = {"none", "leaf", "shadow"};

    public record Set(String cape, String hat, String wings) {}
    private record Cached(Set set, long at) {}

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("leaf-cosmetics.json");
    private static final Map<UUID, Cached> OTHERS = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static Set own = new Set("none", "none", "none");
    private static String server = "";

    private Cosmetics() {}

    private static String str(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : "none";
    }

    private static Set parse(JsonObject o) { return new Set(str(o, "cape"), str(o, "hat"), str(o, "wings")); }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            own = parse(o);
            if (o.has("server")) server = o.get("server").getAsString();
        } catch (Exception ignored) {}
    }

    public static Set own() { return own; }

    public static void setOwn(Set set) {
        own = set;
        JsonObject o = new JsonObject();
        o.addProperty("cape", set.cape());
        o.addProperty("hat", set.hat());
        o.addProperty("wings", set.wings());
        o.addProperty("server", server);
        try {
            Files.writeString(FILE, o.toString());
        } catch (Exception ignored) {}
    }

    /** Returns the cached choice of another player and refreshes it in the background every 60 s. */
    public static Set of(UUID id) {
        if (server.isEmpty() || !(server.startsWith("https://") || server.startsWith("http://localhost"))) return null;
        Cached c = OTHERS.get(id);
        long now = System.currentTimeMillis();
        if (c == null || now - c.at() > 60_000) {
            Set previous = c == null ? null : c.set();
            OTHERS.put(id, new Cached(previous, now));
            String key = id.toString().replace("-", "");
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(server + "/cosmetics?uuids=" + key))
                        .timeout(Duration.ofSeconds(8)).build();
                HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(res -> {
                    if (res.statusCode() != 200) return;
                    try {
                        JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
                        Set set = o.has(key) ? parse(o.getAsJsonObject(key)) : null;
                        OTHERS.put(id, new Cached(set, System.currentTimeMillis()));
                    } catch (Exception ignored) {}
                });
            } catch (IllegalArgumentException ignored) {}
            return previous;
        }
        return c.set();
    }
}
