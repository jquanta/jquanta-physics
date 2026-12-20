package stevin.charts;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.vecmat.d3.Vector3;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

/**
 * Shows how things move in three directions. It works like {@link PlanetaryAnimation}, but every place is a vector.
 *
 * <pre>
 * Animation3D animation = new Animation3D("My animation");
 * animation.addPoint("Satellite", time, Vector3.Col.of(x, y, z));
 * animation.show();
 * </pre>
 *
 * The z-axis points up. What is far away is smaller, and things can hide behind each other. The camera slowly goes around, because
 * that's how you see what is in front. You can also drag the picture with your mouse.
 */
public class Animation3D {

    private static final Color LINE = new Color(0x6F86C9);
    private static final int TAIL_PIECES = 400;
    private static final int STEPS_PER_PIECE = 15;
    /** How far away the camera is. 1 is the edge of everything that you can see. */
    private static final double CAMERA_DISTANCE = 4;
    private static final double DEGREES_PER_PIXEL = 0.4;

    private final String title;
    private final Map<String, List<Snapshot>> bodies = new LinkedHashMap<>();
    private final Map<String, Double> radii = new HashMap<>();
    private final Map<String, Color> colors = new HashMap<>();
    private final List<List<Place>> lines = new ArrayList<>();
    private double playingSeconds = 20;
    private double tailSeconds = Double.POSITIVE_INFINITY;
    private double around = Math.toRadians(-60);
    private double above = Math.toRadians(20);
    private double turn = Math.toRadians(90);
    private Scene scene;

    public Animation3D(String title) {
        this.title = title;
    }

    /**
     * Adds a moment to the body with this name. The first time you use a name, a new body is created. A body with only one point
     * stands still.
     */
    public void addPoint(String bodyName, Duration time, Vector3.Col<Length> position) {
        List<Snapshot> snapshots = bodies.computeIfAbsent(bodyName, name -> new ArrayList<>());
        if (!snapshots.isEmpty() && time.si < snapshots.getLast().seconds) {
            throw new IllegalArgumentException("The time of " + bodyName + " goes back from "
                    + PlanetaryAnimation.NUMBER.format(snapshots.getLast().seconds) + " s to "
                    + PlanetaryAnimation.NUMBER.format(time.si) + " s. Does another body have the same name?");
        }
        snapshots.add(new Snapshot(time.si, Place.of(position)));
        colors.putIfAbsent(bodyName, PlanetaryAnimation.COLORS[(bodies.size() - 1) % PlanetaryAnimation.COLORS.length]);
        scene = null;
    }

    /** Draws a thin line that stands still, from point to point. */
    public void addLine(List<Vector3.Col<Length>> points) {
        if (points.size() < 2) {
            throw new IllegalArgumentException("A line needs at least 2 points, and not " + points.size() + ".");
        }
        lines.add(points.stream().map(Place::of).toList());
        scene = null;
    }

    /** Draws a body in this color. Without this, it gets one that the others don't have yet. */
    public void setColor(String bodyName, Color color) {
        colors.put(bodyName, color);
    }

    /** Draws a body in its real size. Without this, or if it would be too small to see, it is a dot. */
    public void setRadius(String bodyName, Length radius) {
        if (!radius.gt0()) {
            throw new IllegalArgumentException("The radius of " + bodyName + " must be more than 0, and not " + radius + ".");
        }
        radii.put(bodyName, radius.si);
        scene = null;
    }

    /** How long you want to look at the whole animation. Without this, it takes 20 seconds. */
    public void setPlayingTime(Duration playingTime) {
        if (!playingTime.gt0()) {
            throw new IllegalArgumentException("The playing time must be more than 0, and not " + playingTime + ".");
        }
        playingSeconds = playingTime.si;
    }

    /** Shows only the last part of the way that a body has gone, for example the last 100 seconds. */
    public void setTail(Duration tail) {
        if (!tail.gt0()) {
            throw new IllegalArgumentException("The tail must be more than 0, and not " + tail + ".");
        }
        tailSeconds = tail.si;
    }

    /**
     * Where the camera is at the start. The first angle goes around the z-axis, and is 0 above the x-axis. The second tells how
     * high the camera is: 90 degrees looks straight down.
     */
    public void lookFrom(Angle around, Angle above) {
        this.around = around.si;
        this.above = straightUpAtMost(above.si);
    }

    /** How far the camera goes around during the animation. Without this, it's 90 degrees. With 0, it stands still. */
    public void turnCamera(Angle turn) {
        this.turn = turn.si;
    }

    /**
     * Opens a window, and plays the animation. The program stops when you close the window.
     */
    public void show() {
        if (bodies.isEmpty()) {
            throw new IllegalStateException("There is nothing to show yet. First add points to the animation.");
        }
        SwingUtilities.invokeLater(() -> {
            Player player = new Player();
            JButton again = new JButton("Again");
            again.addActionListener(click -> player.play());
            JPanel buttons = new JPanel();
            buttons.setBackground(PlanetaryAnimation.SPACE);
            buttons.add(again);

            JFrame window = new JFrame(title);
            window.add(player);
            window.add(buttons, BorderLayout.SOUTH);
            window.setSize(1200, 800);
            window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    player.timer.stop();
                }
            });
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            player.play();
        });
    }

    /** When the last body stops. */
    double end() {
        return bodies.values().stream().mapToDouble(snapshots -> snapshots.getLast().seconds).max().orElse(0);
    }

    /** Which moment of the animation to show, if it has been playing for so many nanoseconds. */
    double secondsAfter(long nanoseconds) {
        return Math.min(1, nanoseconds / 1e9 / playingSeconds) * end();
    }

    /** Goes around if you drag the picture to the left or the right, and up or down if you drag it down or up. */
    void drag(int pixelsRight, int pixelsDown) {
        around -= Math.toRadians(pixelsRight * DEGREES_PER_PIXEL);
        above = straightUpAtMost(above + Math.toRadians(pixelsDown * DEGREES_PER_PIXEL));
    }

    private static double straightUpAtMost(double angle) {
        return Math.clamp(angle, -Math.PI / 2, Math.PI / 2);
    }

    /** Where a body is at this time. Between two points, it goes in a straight line from one to the other. */
    Place positionAt(String bodyName, double seconds) {
        List<Snapshot> snapshots = bodies.get(bodyName);
        if (seconds <= snapshots.getFirst().seconds) {
            return snapshots.getFirst().place;
        }
        if (seconds >= snapshots.getLast().seconds) {
            return snapshots.getLast().place;
        }
        // The body is between these two. Look in the middle, and forget the half where it is not
        int before = 0;
        int after = snapshots.size() - 1;
        while (after - before > 1) {
            int middle = (before + after) / 2;
            if (snapshots.get(middle).seconds <= seconds) {
                before = middle;
            } else {
                after = middle;
            }
        }
        Snapshot from = snapshots.get(before);
        Snapshot to = snapshots.get(after);
        return from.place.towards(to.place, (seconds - from.seconds) / (to.seconds - from.seconds));
    }

    /** Draws one moment of the animation: first what is far away, and then what is in front of it. */
    void draw(Graphics2D g, int width, int height, double seconds) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        PlanetaryAnimation.drawSky(g, width, height);

        View view = new View(width, height, seconds);
        List<Piece> pieces = new ArrayList<>();
        for (List<Place> line : lines) {
            for (int i = 1; i < line.size(); i++) {
                pieces.add(stroke(view, List.of(line.get(i - 1), line.get(i)), LINE, 0.6, 1));
            }
        }
        for (String name : bodies.keySet()) {
            addTail(pieces, view, name, seconds);
            Dot dot = view.dot(positionAt(name, seconds));
            double radius = view.radius(name, dot);
            pieces.add(new Piece(dot.near, () -> PlanetaryAnimation.drawBody(g, dot.pixel, radius, colors.get(name))));
        }
        pieces.sort(Comparator.comparingDouble(Piece::near));
        for (Piece piece : pieces) {
            if (piece.path == null) {
                piece.body.run();
            } else {
                g.setColor(piece.color);
                g.setStroke(piece.stroke);
                g.draw(piece.path);
            }
        }

        PlanetaryAnimation.drawNames(g, width, bodies.keySet().stream().filter(name -> !view.isHidden(name, seconds))
                .map(name -> {
                    Dot dot = view.dot(positionAt(name, seconds));
                    return new PlanetaryAnimation.Spot(name, colors.get(name), dot.pixel, view.radius(name, dot));
                }).toList());
        PlanetaryAnimation.drawClock(g, PlanetaryAnimation.Clock.bestFor(end()).text(seconds), end() / playingSeconds);
        PlanetaryAnimation.drawScale(g, width, height, view.pixelsPerMeter);
    }

    /** In pieces, from old to new. An old piece is thinner, and you can almost look through it. */
    private void addTail(List<Piece> pieces, View view, String name, double seconds) {
        double first = bodies.get(name).getFirst().seconds;
        double start = Math.max(first, seconds - tailSeconds);
        double stop = Math.min(bodies.get(name).getLast().seconds, seconds);
        double length = Math.min(tailSeconds, end() - first);
        // If you want to see the whole way, the oldest part stays visible
        double oldest = Double.isInfinite(tailSeconds) ? 0.3 : 0;
        for (int piece = 0; piece < TAIL_PIECES; piece++) {
            double from = Math.max(start, seconds - length * (TAIL_PIECES - piece) / TAIL_PIECES);
            double to = Math.min(stop, seconds - length * (TAIL_PIECES - piece - 1) / TAIL_PIECES);
            if (from >= to) {
                continue;
            }
            List<Place> places = new ArrayList<>();
            for (int i = 0; i <= STEPS_PER_PIECE; i++) {
                places.add(positionAt(name, from + (to - from) * i / STEPS_PER_PIECE));
            }
            double young = (piece + 1.0) / TAIL_PIECES;
            pieces.add(stroke(view, places, colors.get(name), oldest + (1 - oldest) * Math.pow(young, 1.4), 0.8 + 2.2 * young));
        }
    }

    /** A bit weaker and thinner if it's far away. */
    private Piece stroke(View view, List<Place> places, Color color, double light, double thickness) {
        Path2D path = new Path2D.Double();
        for (int i = 0; i < places.size(); i++) {
            Point2D pixel = view.dot(places.get(i)).pixel;
            if (i == 0) {
                path.moveTo(pixel.getX(), pixel.getY());
            } else {
                path.lineTo(pixel.getX(), pixel.getY());
            }
        }
        Dot middle = view.dot(places.get(places.size() / 2));
        double part = (middle.near / view.scene.radius + 1) / 2;
        return new Piece(middle.near, path,
                PlanetaryAnimation.transparent(color, (int) (230 * light * Math.clamp(0.4 + 0.6 * part, 0, 1))),
                new BasicStroke((float) (thickness * middle.zoom), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND), null);
    }

    /** A place in space, in meters. */
    record Place(double x, double y, double z) {

        static Place of(Vector3.Col<Length> position) {
            return new Place(position.x().si, position.y().si, position.z().si);
        }

        Place towards(Place other, double part) {
            return new Place(x + part * (other.x - x), y + part * (other.y - y), z + part * (other.z - z));
        }

        double distanceTo(Place other) {
            return Math.hypot(Math.hypot(other.x - x, other.y - y), other.z - z);
        }
    }

    private record Snapshot(double seconds, Place place) {
    }

    /** Where you see a place on the screen, how many meters it is closer than the middle, and how much larger that makes it. */
    record Dot(Point2D pixel, double near, double zoom) {
    }

    /** Something to draw: a part of a line, or a body. */
    private record Piece(double near, Path2D path, Color color, Stroke stroke, Runnable body) {

        Piece(double near, Runnable body) {
            this(near, null, null, null, body);
        }
    }

    /** A ball around everything, also around the places where something will come later. It fits on the screen from every side. */
    private record Scene(Place middle, double radius) {
    }

    private Scene scene() {
        List<Place> all = new ArrayList<>();
        lines.forEach(all::addAll);
        bodies.values().forEach(snapshots -> snapshots.forEach(snapshot -> all.add(snapshot.place)));
        double[] x = all.stream().mapToDouble(Place::x).toArray();
        double[] y = all.stream().mapToDouble(Place::y).toArray();
        double[] z = all.stream().mapToDouble(Place::z).toArray();
        Place middle = new Place(middle(x), middle(y), middle(z));

        double radius = all.stream().mapToDouble(middle::distanceTo).max().orElse(0);
        for (String name : bodies.keySet()) {
            for (Snapshot snapshot : bodies.get(name)) {
                radius = Math.max(radius, middle.distanceTo(snapshot.place) + radii.getOrDefault(name, 0.0));
            }
        }
        // One meter if everything is in the same place
        return new Scene(middle, radius > 0 ? radius : 1);
    }

    private static double middle(double[] values) {
        double lowest = Double.POSITIVE_INFINITY;
        double highest = Double.NEGATIVE_INFINITY;
        for (double value : values) {
            lowest = Math.min(lowest, value);
            highest = Math.max(highest, value);
        }
        return (lowest + highest) / 2;
    }

    /** Translates places in space to places on the screen, for where the camera is now. */
    class View {

        private final int width;
        private final int height;
        private final Scene scene;
        private final double around;
        private final double pixelsPerMeter;

        View(int width, int height, double seconds) {
            if (Animation3D.this.scene == null) {
                Animation3D.this.scene = scene();
            }
            this.width = width;
            this.height = height;
            scene = Animation3D.this.scene;
            around = Animation3D.this.around + (end() == 0 ? 0 : turn * seconds / end());
            // You see a bit less than half of a ball, so it looks larger than a flat circle in the middle
            double largerBall = CAMERA_DISTANCE / Math.sqrt(CAMERA_DISTANCE * CAMERA_DISTANCE - 1);
            pixelsPerMeter = 0.46 * Math.min(width, height) / scene.radius / largerBall;
        }

        Dot dot(Place place) {
            double x = place.x - scene.middle.x;
            double y = place.y - scene.middle.y;
            double z = place.z - scene.middle.z;
            double right = y * Math.cos(around) - x * Math.sin(around);
            double outward = x * Math.cos(around) + y * Math.sin(around);
            double up = z * Math.cos(above) - outward * Math.sin(above);
            double near = outward * Math.cos(above) + z * Math.sin(above);
            double zoom = CAMERA_DISTANCE / (CAMERA_DISTANCE - near / scene.radius);
            return new Dot(new Point2D.Double(width / 2.0 + right * pixelsPerMeter * zoom,
                    height / 2.0 - up * pixelsPerMeter * zoom), near, zoom);
        }

        /** How large a body is on the screen. */
        double radius(String name, Dot dot) {
            return Math.max(PlanetaryAnimation.DOT_RADIUS, radii.getOrDefault(name, 0.0) * pixelsPerMeter * dot.zoom);
        }

        /** If a larger body is in front of it. */
        boolean isHidden(String name, double seconds) {
            Dot dot = dot(positionAt(name, seconds));
            return bodies.keySet().stream().anyMatch(other -> {
                Dot front = dot(positionAt(other, seconds));
                return front.near > dot.near && front.pixel.distance(dot.pixel) < radius(other, front)
                        && radius(other, front) > radius(name, dot);
            });
        }
    }

    /** Shows the moment that belongs to the time on a real clock, so a slow computer doesn't make the bodies go slower. */
    private class Player extends JPanel {

        private final Timer timer = new Timer(PlanetaryAnimation.MILLISECONDS_PER_PICTURE, tick -> next());
        private long start;
        private double seconds;

        Player() {
            MouseAdapter mouse = new MouseAdapter() {
                private Point last;

                @Override
                public void mousePressed(MouseEvent event) {
                    last = event.getPoint();
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    drag(event.getX() - last.x, event.getY() - last.y);
                    last = event.getPoint();
                    repaint();
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        void play() {
            start = System.nanoTime();
            timer.start();
        }

        private void next() {
            seconds = secondsAfter(System.nanoTime() - start);
            if (seconds == end()) {
                timer.stop();
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            draw((Graphics2D) g.create(), getWidth(), getHeight(), seconds);
        }
    }
}
