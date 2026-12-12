package foodrescue.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class RealMapPanel extends JPanel {

    public interface TileLoader {
        BufferedImage load(int zoom, int x, int y) throws Exception;
    }

    private static final int TILE = 256;
    private static final int MIN_ZOOM = 3;
    private static final int MAX_ZOOM = 19;
    private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger FAILURES = new AtomicInteger();
    private static final Map<String, Long> RETRY_AT = new ConcurrentHashMap<>();
    private static final Map<String, Integer> TILE_FAILURES = new ConcurrentHashMap<>();
    private static final long FIRST_RETRY_MS = 2000;
    private static final long MAX_RETRY_MS = 30000;
    private static final long ZOOM_STEP_MS = 150;
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "map-tiles");
        t.setDaemon(true);
        return t;
    });

    static TileLoader loader = RealMapPanel::fetchOsmTile;

    private double centerX;
    private double centerY;
    private int zoom = 14;
    private Point dragStart;
    private double wheelTotal;
    private long lastWheelZoom;
    private double homeLat = 42.3601;
    private double homeLon = -71.0589;
    private int homeZoom = 13;
    private double dragCenterX;
    private double dragCenterY;

    public RealMapPanel() {
        setBackground(new Color(232, 236, 228));
        setCenter(42.3601, -71.0589, 13);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragStart = e.getPoint();
                dragCenterX = centerX;
                dragCenterY = centerY;
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragStart = null;
                setCursor(Cursor.getDefaultCursor());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart != null) {
                    centerX = dragCenterX - (e.getX() - dragStart.x);
                    centerY = dragCenterY - (e.getY() - dragStart.y);
                    repaint();
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                wheelTotal += e.getPreciseWheelRotation();
                long now = System.currentTimeMillis();
                if (Math.abs(wheelTotal) >= 1.0 && now - lastWheelZoom >= ZOOM_STEP_MS) {
                    zoomAt(wheelTotal < 0 ? 1 : -1, e.getPoint());
                    wheelTotal = 0;
                    lastWheelZoom = now;
                } else if (Math.abs(wheelTotal) >= 1.0) {
                    wheelTotal = Math.signum(wheelTotal);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    zoomAt(1, e.getPoint());
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public final void setCenter(double lat, double lon, int newZoom) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, newZoom));
        centerX = lonToX(lon, zoom);
        centerY = latToY(lat, zoom);
        rememberHome();
        repaint();
    }

    public void resetView() {
        zoom = homeZoom;
        centerX = lonToX(homeLon, zoom);
        centerY = latToY(homeLat, zoom);
        repaint();
    }

    private void rememberHome() {
        homeZoom = zoom;
        homeLon = xToLon(centerX, zoom);
        homeLat = yToLat(centerY, zoom);
    }

    public void fitTo(List<double[]> points, int padding) {
        if (points.isEmpty()) {
            return;
        }
        if (points.size() == 1) {
            setCenter(points.get(0)[0], points.get(0)[1], 16);
            return;
        }
        double minLat = 90;
        double maxLat = -90;
        double minLon = 180;
        double maxLon = -180;
        for (double[] p : points) {
            minLat = Math.min(minLat, p[0]);
            maxLat = Math.max(maxLat, p[0]);
            minLon = Math.min(minLon, p[1]);
            maxLon = Math.max(maxLon, p[1]);
        }
        int width = Math.max(200, getWidth() > 0 ? getWidth() : getPreferredSize().width) - padding * 2;
        int height = Math.max(150, getHeight() > 0 ? getHeight() : getPreferredSize().height) - padding * 2;
        int best = MIN_ZOOM;
        for (int z = 17; z >= MIN_ZOOM; z--) {
            double w = lonToX(maxLon, z) - lonToX(minLon, z);
            double h = latToY(minLat, z) - latToY(maxLat, z);
            if (w <= width && h <= height) {
                best = z;
                break;
            }
        }
        zoom = best;
        centerX = (lonToX(minLon, zoom) + lonToX(maxLon, zoom)) / 2;
        centerY = (latToY(minLat, zoom) + latToY(maxLat, zoom)) / 2;
        rememberHome();
        repaint();
    }

    public Point2D toScreen(double lat, double lon) {
        return new Point2D.Double(lonToX(lon, zoom) - centerX + getWidth() / 2.0,
                latToY(lat, zoom) - centerY + getHeight() / 2.0);
    }

    public int getZoom() {
        return zoom;
    }

    private void zoomAt(int delta, Point at) {
        int next = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + delta));
        if (next == zoom) {
            return;
        }
        double worldX = centerX + at.x - getWidth() / 2.0;
        double worldY = centerY + at.y - getHeight() / 2.0;
        double scale = Math.pow(2, next - zoom);
        centerX = worldX * scale - (at.x - getWidth() / 2.0);
        centerY = worldY * scale - (at.y - getHeight() / 2.0);
        zoom = next;
        repaint();
    }

    @Override
    protected final void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        paintTiles(g2);
        paintOverlay(g2);
        paintAttribution(g2);
        g2.dispose();
    }

    protected void paintOverlay(Graphics2D g2) {
    }

    private void paintTiles(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        double left = centerX - w / 2.0;
        double top = centerY - h / 2.0;
        int count = 1 << zoom;
        int firstX = (int) Math.floor(left / TILE);
        int firstY = (int) Math.floor(top / TILE);
        int lastX = (int) Math.floor((left + w) / TILE);
        int lastY = (int) Math.floor((top + h) / TILE);
        boolean missing = false;
        for (int ty = firstY; ty <= lastY; ty++) {
            for (int tx = firstX; tx <= lastX; tx++) {
                int sx = (int) Math.round(tx * TILE - left);
                int sy = (int) Math.round(ty * TILE - top);
                if (ty < 0 || ty >= count) {
                    continue;
                }
                int wrappedX = Math.floorMod(tx, count);
                BufferedImage tile = tile(zoom, wrappedX, ty);
                if (tile != null) {
                    g2.drawImage(tile, sx, sy, TILE, TILE, null);
                } else {
                    missing = true;
                    g2.setColor(new Color(226, 230, 222));
                    g2.fillRect(sx, sy, TILE, TILE);
                    g2.setColor(new Color(214, 219, 210));
                    g2.drawRect(sx, sy, TILE, TILE);
                }
            }
        }
        if (missing && FAILURES.get() >= 3) {
            String text = "Map tiles could not be loaded. Check the internet connection.";
            g2.setFont(new Font("Helvetica Neue", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(text) + 24;
            g2.setColor(new Color(184, 58, 52, 230));
            g2.fill(new RoundRectangle2D.Double((w - tw) / 2.0, 12, tw, 28, 14, 14));
            g2.setColor(Color.WHITE);
            g2.drawString(text, (w - tw) / 2 + 12, 31);
        }
    }

    private void paintAttribution(Graphics2D g2) {
        String text = "© OpenStreetMap contributors";
        g2.setFont(new Font("Helvetica Neue", Font.PLAIN, 10));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(text) + 10;
        g2.setColor(new Color(255, 255, 255, 210));
        g2.fillRect(getWidth() - tw, getHeight() - 16, tw, 16);
        g2.setColor(new Color(60, 60, 60));
        g2.drawString(text, getWidth() - tw + 5, getHeight() - 4);
        g2.setStroke(new BasicStroke(1f));
    }

    private BufferedImage tile(int z, int x, int y) {
        String key = z + "/" + x + "/" + y;
        BufferedImage image = CACHE.get(key);
        if (image != null) {
            return image;
        }
        Long retryAt = RETRY_AT.get(key);
        if (retryAt != null && System.currentTimeMillis() < retryAt) {
            return null;
        }
        if (LOADING.add(key)) {
            POOL.submit(() -> {
                try {
                    BufferedImage loaded = loader.load(z, x, y);
                    if (loaded != null) {
                        CACHE.put(key, loaded);
                        RETRY_AT.remove(key);
                        TILE_FAILURES.remove(key);
                        FAILURES.set(0);
                    } else {
                        tileFailed(key);
                    }
                } catch (Exception e) {
                    tileFailed(key);
                } finally {
                    LOADING.remove(key);
                    SwingUtilities.invokeLater(this::repaint);
                }
            });
        }
        return null;
    }

    private static void tileFailed(String key) {
        FAILURES.incrementAndGet();
        int failures = TILE_FAILURES.merge(key, 1, Integer::sum);
        long wait = Math.min(MAX_RETRY_MS, FIRST_RETRY_MS << Math.min(failures - 1, 4));
        RETRY_AT.put(key, System.currentTimeMillis() + wait);
    }

    private static BufferedImage fetchOsmTile(int z, int x, int y) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://tile.openstreetmap.org/" + z + "/" + x + "/" + y + ".png"))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", GeoService.USER_AGENT)
                .GET()
                .build();
        HttpResponse<byte[]> response = GeoService.HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + response.statusCode());
        }
        return ImageIO.read(new ByteArrayInputStream(response.body()));
    }

    static double lonToX(double lon, int z) {
        return (lon + 180.0) / 360.0 * TILE * (1 << z);
    }

    static double xToLon(double x, int z) {
        return x / (TILE * (double) (1 << z)) * 360.0 - 180.0;
    }

    static double yToLat(double y, int z) {
        double n = Math.PI - 2.0 * Math.PI * y / (TILE * (double) (1 << z));
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }

    static double latToY(double lat, int z) {
        double rad = Math.toRadians(Math.max(-85.0511, Math.min(85.0511, lat)));
        return (1 - Math.log(Math.tan(rad) + 1 / Math.cos(rad)) / Math.PI) / 2 * TILE * (1 << z);
    }
}
