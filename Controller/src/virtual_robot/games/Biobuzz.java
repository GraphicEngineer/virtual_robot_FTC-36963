package virtual_robot.games;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import org.dyn4j.dynamics.Body;
import org.dyn4j.dynamics.BodyFixture;
import org.dyn4j.geometry.Convex;
import org.dyn4j.geometry.MassType;
import org.dyn4j.geometry.Rectangle;
import org.dyn4j.geometry.Circle;

import virtual_robot.config.Config;
import virtual_robot.controller.Filters;
import virtual_robot.controller.Game;
import virtual_robot.controller.VirtualField;

/**
 * Biobuzz custom field layout calibrated exactly for a 648x648 backdrop image.
 * Implements automated visual layering to display overlay elements above the robot.
 */
public final class Biobuzz extends Game {

    // Conversion multiplier: 3.584 meters total field / 648 total pixels
    private static final double METERS_PER_PIXEL = 3.584 / 648.0;

    @Override
    public void initialize() {
        super.initialize();

        // 1. Define the Central Horizontal Barriers (The long green bars)
        // Calibrated from pixel widths/heights: 188px wide, 12px tall
        Rectangle westCentralBarrierShape = new Rectangle(12 * METERS_PER_PIXEL, 188 * METERS_PER_PIXEL);
        Rectangle eastCentralBarrierShape = new Rectangle(12 * METERS_PER_PIXEL, 188 * METERS_PER_PIXEL);

        // Move center points relative to center origin (0,0)
        // Top bar sits at pixel Y=108, Bottom bar sits at pixel Y=-108
        westCentralBarrierShape.translate(112 * METERS_PER_PIXEL, 0);
        eastCentralBarrierShape.translate(-112 * METERS_PER_PIXEL, 0);


        // 2. Define the Small Perimeter Circles (The 4 outer green zones)
        // Radius is 15 pixels across
        // =====================================================================
        // 2. THE PERIPHERAL FLOWER SCORING ZONES (TIGHTER FIT TO REMOVE GAP HITBOXES)
        // =====================================================================
        // Shrink the physics circle radius down (e.g., from 15 pixels down to 10 pixels)
        // This stops the hitbox from ballooning out into the empty gap spaces!
        double circleRadiusMeters = 11 * METERS_PER_PIXEL;
        Circle northFlower = new Circle(circleRadiusMeters);
        Circle southCircleShape = new Circle(circleRadiusMeters);
        Circle westCircleShape = new Circle(circleRadiusMeters);
        Circle eastCircleShape = new Circle(circleRadiusMeters);

        // Distance in pixels to shift them right from their perspective (Keep your 6.0 tweak)
        double shiftPixels = 6.0;
        double shiftMeters = shiftPixels * METERS_PER_PIXEL;

        // North Flower: Shift left (-X) on screen
        northFlower.translate((-104 * METERS_PER_PIXEL) - shiftMeters,
                VirtualField.HALF_FIELD_WIDTH_METERS - circleRadiusMeters);

        // South Flower: Shift right (+X) on screen
        southCircleShape.translate((104 * METERS_PER_PIXEL) + shiftMeters,
                -VirtualField.HALF_FIELD_WIDTH_METERS + circleRadiusMeters);

        // West Flower: Shift down (-Y) on screen
        westCircleShape.translate(-VirtualField.HALF_FIELD_WIDTH_METERS + circleRadiusMeters,
                (-104 * METERS_PER_PIXEL) - shiftMeters);

        // East Flower: Shift up (+Y) on screen
        eastCircleShape.translate(VirtualField.HALF_FIELD_WIDTH_METERS - circleRadiusMeters,
                (104 * METERS_PER_PIXEL) + shiftMeters);

        // 3. Compile and load all bodies into the active dyn4j space
        Convex[] convexes = new Convex[]{
                westCentralBarrierShape,
                eastCentralBarrierShape,
                northFlower,
                southCircleShape,
                westCircleShape,
                eastCircleShape
        };

        for (Convex convex : convexes) {
            Body body = new Body();
            BodyFixture fixture = body.addFixture(convex);

            // Reuses the perimeter wall properties so wheels bounce/slide accurately
            fixture.setFilter(Filters.WALL_FILTER);

            // MassType.INFINITE locks the objects solidly to the floor surface
            body.setMass(MassType.INFINITE);
            world.addBody(body);
        }

        // =====================================================================
        // VISUAL LAYERING: INJECTS YOUR TRANSPARENT OVERLAY ONTO THE TOP LAYER
        // =====================================================================
        Platform.runLater(() -> {
            try {
                // Safely grab the public getFieldPane() method from the controller context
                if (controller != null && controller.getFieldPane() != null) {
                    Pane activeFieldPane = controller.getFieldPane();

                    // Load the transparent 648x648 structure overlay from the assets bundle
                    java.io.InputStream imgStream = Config.class.getResourceAsStream("/virtual_robot/assets/Biobuzz_Overlay.png");

                    if (imgStream != null) {
                        Image overlayImage = new Image(imgStream);
                        ImageView foregroundView = new ImageView(overlayImage);

                        // Force the overlay sizing to scale evenly across the field pane surface
                        foregroundView.setFitWidth(Config.FIELD_WIDTH);
                        foregroundView.setFitHeight(Config.FIELD_WIDTH);

                        // Pushes the overlay graphic directly into the stack layout above the driving robot
                        activeFieldPane.getChildren().add(foregroundView);
                    }
                }
            } catch (Exception e) {
                System.out.println("Could not auto-inject overlay graphic layer.");
            }
        });
        // =====================================================================
    }

    @Override public void resetGameElements() { }
    @Override public boolean hasHumanPlayer() { return false; }
    @Override public boolean isHumanPlayerAuto() { return false; }
    @Override public void setHumanPlayerAuto(boolean selected) { }
    @Override public void updateHumanPlayerState(double millis) { }
    @Override public void requestHumanPlayerAction() { }
    @Override public boolean isHumanPlayerActionRequested() { return false; }
    @Override public void stopGameElements() { }
}
