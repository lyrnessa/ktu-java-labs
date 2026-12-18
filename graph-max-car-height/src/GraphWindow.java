import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Graphical user interface: draws the graph (towns and roads with height limits)
 * and the result of MaxCarHeight.maxHeights() - the best routes and the max height of every town.
 */
public class GraphWindow extends JPanel {

    private static final Color ROAD = new Color(150, 150, 145);
    private static final Color BEST_ROAD = new Color(29, 158, 117);
    private static final Color START = new Color(175, 169, 236);
    private static final Color REACHED = new Color(159, 225, 203);
    private static final Color UNREACHED = new Color(211, 209, 199);
    private static final Color TEXT = new Color(44, 44, 42);
    private static final int R = 22;                 // radius of a town circle

    private static int windowsOpened = 0;            // to place every new window a bit lower
    private static double[][] nextLayout = null;     // town coordinates for the next window (optional)

    private final String title;
    private final int n;
    private final int start;
    private final List<List<MaxCarHeight.Road>> graph;
    private final double[] best;
    private final int[] prev;
    private final double[][] layout;                 // layout[town] = {x, y}, or null = circle

    // Copies the current graph and results, because the next example will overwrite them.
    GraphWindow(String title, int start) {
        this.title = title;
        this.n = MaxCarHeight.n;
        this.start = start;
        this.graph = new ArrayList<>();
        for (List<MaxCarHeight.Road> roads : MaxCarHeight.graph) {
            graph.add(new ArrayList<>(roads));
        }
        this.best = MaxCarHeight.best.clone();
        this.prev = MaxCarHeight.prev.clone();
        this.layout = nextLayout;
        nextLayout = null;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(720, 600));
    }

    // Optional: coordinates of the towns for the next window, xy[town] = {x, y} (y goes up).
    // If it is not called, the towns are placed on a circle.
    static void setLayout(double[][] xy) {
        nextLayout = xy;
    }

    // Opens a window for the graph that is currently in MaxCarHeight (call after maxHeights).
    static void show(int start) {
        windowsOpened++;
        GraphWindow panel = new GraphWindow("Example " + windowsOpened, start);
        int offset = 40 * (windowsOpened - 1);
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(panel.title);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.add(panel);
            frame.pack();
            frame.setLocation(80 + offset, 60 + offset);
            frame.setVisible(true);
        });
    }

    // Position of a town on the screen: from the given layout, or evenly on a circle.
    private Point position(int town) {
        if (layout != null) {
            double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
            double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
            for (int t = 1; t <= n; t++) {
                minX = Math.min(minX, layout[t][0]); maxX = Math.max(maxX, layout[t][0]);
                minY = Math.min(minY, layout[t][1]); maxY = Math.max(maxY, layout[t][1]);
            }
            int left = 110, right = getWidth() - 110, top = 90, bottom = getHeight() - 90;
            double sx = (maxX > minX) ? (right - left) / (maxX - minX) : 0;
            double sy = (maxY > minY) ? (bottom - top) / (maxY - minY) : 0;
            double s = Math.min(sx == 0 ? sy : sx, sy == 0 ? sx : sy);   // same scale in x and y
            double w = (maxX - minX) * s, h = (maxY - minY) * s;
            double x0 = (getWidth() - w) / 2, y0 = (getHeight() - h) / 2 + 10;
            return new Point((int) Math.round(x0 + (layout[town][0] - minX) * s),
                             (int) Math.round(y0 + (maxY - layout[town][1]) * s));
        }
        int cx = getWidth() / 2;
        int cy = getHeight() / 2 + 10;
        int radius = Math.min(getWidth(), getHeight()) / 2 - 90;
        double angle = -Math.PI / 2 + 2 * Math.PI * (town - 1) / n;
        return new Point(cx + (int) Math.round(radius * Math.cos(angle)),
                         cy + (int) Math.round(radius * Math.sin(angle)));
    }

    // true if the road a-b is on one of the best routes (one town is prev of the other)
    private boolean isBestRoad(int a, int b) {
        return (best[b] > 0 && prev[b] == a) || (best[a] > 0 && prev[a] == b);
    }

    private static String format(double x) {
        return String.format(java.util.Locale.US, "%.1f", x);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // title
        g.setColor(TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString(title + "   (start town: " + start + ")", 20, 30);

        // 1) roads (each two-way road is stored twice, draw it once: when a < b)
        for (int a = 1; a <= n; a++) {
            for (MaxCarHeight.Road road : graph.get(a)) {
                int b = road.to;
                if (a > b && hasRoad(b, a)) continue;
                Point p = position(a), q = position(b);
                boolean bestRoad = isBestRoad(a, b);
                g.setColor(bestRoad ? BEST_ROAD : ROAD);
                if (bestRoad) {
                    g.setStroke(new BasicStroke(4f));
                } else {
                    g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                            10f, new float[]{6f, 5f}, 0f));
                }
                g.drawLine(p.x, p.y, q.x, q.y);
                drawLabel(g, format(road.limit), (p.x + q.x) / 2, (p.y + q.y) / 2);
            }
        }

        // 2) towns
        g.setStroke(new BasicStroke(1.2f));
        for (int town = 1; town <= n; town++) {
            Point p = position(town);
            Color fill = (town == start) ? START : (best[town] > 0 ? REACHED : UNREACHED);
            g.setColor(fill);
            g.fillOval(p.x - R, p.y - R, 2 * R, 2 * R);
            g.setColor(TEXT);
            g.drawOval(p.x - R, p.y - R, 2 * R, 2 * R);

            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            String num = String.valueOf(town);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(num, p.x - fm.stringWidth(num) / 2, p.y + fm.getAscent() / 2 - 2);

            String info = (town == start) ? "start"
                        : (best[town] > 0 ? "max " + format(best[town]) : "unreachable");
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            fm = g.getFontMetrics();
            // put the text in the direction that is farthest from all roads of this town
            double angle = freeDirection(town);
            double cos = Math.cos(angle), sin = Math.sin(angle);
            if (Math.abs(cos) < 1e-9) cos = 0;
            if (Math.abs(sin) < 1e-9) sin = 0;
            int w = fm.stringWidth(info), h = fm.getAscent();
            // the text box touches the circle from outside in the chosen direction
            int cx = p.x + (int) Math.round(cos * (R + 6) + Math.signum(cos) * (w / 2.0 + 2));
            int cy = p.y + (int) Math.round(sin * (R + 6) + Math.signum(sin) * (h / 2.0 + 2));
            int tx = Math.max(4, Math.min(getWidth() - w - 4, cx - w / 2));   // stay inside the window
            int ty = cy + h / 2 - 1;
            g.setColor(Color.WHITE);
            g.fillRect(tx - 2, ty - fm.getAscent(), fm.stringWidth(info) + 4, fm.getHeight());
            g.setColor(TEXT);
            g.drawString(info, tx, ty);
        }

        // 3) legend
        int y = getHeight() - 20;
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(BEST_ROAD);
        g.setStroke(new BasicStroke(4f));
        g.drawLine(20, y - 5, 50, y - 5);
        g.setColor(TEXT);
        g.drawString("road on a best route", 58, y);
        g.setColor(ROAD);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{6f, 5f}, 0f));
        g.drawLine(220, y - 5, 250, y - 5);
        g.setColor(TEXT);
        g.drawString("other road (number = height limit)", 258, y);
    }

    // Chooses a direction (angle) around the town where no road goes, for the town's text.
    private double freeDirection(int town) {
        Point p = position(town);
        List<Double> roadAngles = new ArrayList<>();
        for (int other = 1; other <= n; other++) {
            if (other != town && (hasRoad(town, other) || hasRoad(other, town))) {
                Point q = position(other);
                roadAngles.add(Math.atan2(q.y - p.y, q.x - p.x));
            }
        }
        double bestAngle = -Math.PI / 2, bestGap = -1;
        for (int k = 0; k < 8; k++) {
            double a = -Math.PI / 2 + k * Math.PI / 4;     // up, up-right, right, ...
            double gap = Math.PI;
            for (double r : roadAngles) {
                double d = Math.abs(Math.atan2(Math.sin(a - r), Math.cos(a - r)));
                gap = Math.min(gap, d);
            }
            if (gap > bestGap + 1e-9) {
                bestGap = gap;
                bestAngle = a;
            }
        }
        return bestAngle;
    }

    private boolean hasRoad(int from, int to) {
        for (MaxCarHeight.Road road : graph.get(from)) {
            if (road.to == to) return true;
        }
        return false;
    }

    // a small white box with text, used for the height limits on the roads
    private void drawLabel(Graphics2D g, String text, int x, int y) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 8, h = fm.getHeight();
        g.setColor(Color.WHITE);
        g.fillRoundRect(x - w / 2, y - h / 2, w, h, 6, 6);
        g.setColor(TEXT);
        g.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 2 - 2);
    }
}
