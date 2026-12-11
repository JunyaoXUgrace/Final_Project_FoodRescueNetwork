package foodrescue.ui;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GeoService {

    public interface Lookup {
        double[] geocode(String address) throws Exception;

        List<double[]> route(double[] from, double[] to) throws Exception;
    }

    static final String USER_AGENT = "FoodRescueNetwork/1.0 (Northeastern INFO 5100 student project)";
    static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private static final Pattern LAT_LON = Pattern.compile("\"lat\"\\s*:\\s*\"(-?[0-9.]+)\"\\s*,\\s*\"lon\"\\s*:\\s*\"(-?[0-9.]+)\"");
    private static final Pattern PAIR = Pattern.compile("\\[\\s*(-?[0-9.]+)\\s*,\\s*(-?[0-9.]+)\\s*\\]");
    private static final Map<String, double[]> GEOCODE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, List<double[]>> ROUTE_CACHE = new ConcurrentHashMap<>();
    private static final Object NOMINATIM_LOCK = new Object();
    private static long lastNominatimCall;

    static Lookup lookup = new Lookup() {
        @Override
        public double[] geocode(String address) throws Exception {
            return nominatim(address);
        }

        @Override
        public List<double[]> route(double[] from, double[] to) throws Exception {
            return osrm(from, to);
        }
    };

    private GeoService() {
    }

    public static double[] geocode(String address) {
        if (address == null || address.isBlank()) {
            return null;
        }
        String key = address.strip().toLowerCase(Locale.ROOT);
        double[] cached = GEOCODE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            double[] found = lookup.geocode(address.strip());
            if (found != null) {
                GEOCODE_CACHE.put(key, found);
            }
            return found;
        } catch (Exception e) {
            return null;
        }
    }

    public static List<double[]> route(double[] from, double[] to) {
        String key = from[0] + "," + from[1] + ";" + to[0] + "," + to[1];
        List<double[]> cached = ROUTE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            List<double[]> path = lookup.route(from, to);
            if (path != null && path.size() >= 2) {
                ROUTE_CACHE.put(key, path);
                return path;
            }
        } catch (Exception e) {
            return List.of(from, to);
        }
        return List.of(from, to);
    }

    private static double[] nominatim(String address) throws Exception {
        synchronized (NOMINATIM_LOCK) {
            long wait = 1100 - (System.currentTimeMillis() - lastNominatimCall);
            if (wait > 0) {
                Thread.sleep(wait);
            }
            lastNominatimCall = System.currentTimeMillis();
        }
        String url = "https://nominatim.openstreetmap.org/search?format=json&limit=1&countrycodes=us&q="
                + URLEncoder.encode(address, StandardCharsets.UTF_8);
        String body = get(url);
        Matcher m = LAT_LON.matcher(body);
        if (!m.find()) {
            return null;
        }
        return new double[] {Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))};
    }

    private static List<double[]> osrm(double[] from, double[] to) throws Exception {
        String url = String.format(Locale.ROOT,
                "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson",
                from[1], from[0], to[1], to[0]);
        String body = get(url);
        int start = body.indexOf("\"coordinates\"");
        if (start < 0) {
            return null;
        }
        int end = body.indexOf("]]", start);
        if (end < 0) {
            return null;
        }
        List<double[]> path = new ArrayList<>();
        Matcher m = PAIR.matcher(body.substring(start, end + 2));
        while (m.find()) {
            path.add(new double[] {Double.parseDouble(m.group(2)), Double.parseDouble(m.group(1))});
        }
        return path;
    }

    static String get(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + response.statusCode());
        }
        return response.body();
    }
}
