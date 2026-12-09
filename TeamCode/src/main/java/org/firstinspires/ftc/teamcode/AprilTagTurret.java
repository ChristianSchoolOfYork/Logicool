package org.firstinspires.ftc.teamcode;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "AprilTag Turret (Fixed Camera)")
public class AprilTagTurret extends LinearOpMode {

    // Measured on the real mechanism
    private static final double TICKS_PER_DEGREE = 0.535;

    // Tags to track (IDs 30-45)
    private static final int MIN_TAG_ID = 30;
    private static final int MAX_TAG_ID = 45;
    private static final double TAG_SIZE_INCHES = 6.5;   // black square size, check the game manual

    // Aiming
    private static final double BEARING_SIGN = -1.0;     // the sign that turned toward the tag
    private static final double CAMERA_OFFSET_DEG = 0.0; // keep 0 if you zero with the X button
    private static final double MAX_TARGET_DEG = 90.0;

    private static final double MOVE_POWER = 0.01;   // lower this to cut overshoot

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;
    private int lockedId = -1;
    private double smoothBearing = 0;
    private int targetTicks = 0;
    private boolean settled = true;

    @Override
    public void runOpMode() {
        DcMotorEx turret = hardwareMap.get(DcMotorEx.class, "motor");
        // No encoder reset here: the zero set with X survives between runs
        turret.setTargetPosition(turret.getCurrentPosition());
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        turret.setTargetPositionTolerance(1);   // the default is several ticks, which is many degrees here
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        AprilTagLibrary.Builder libBuilder = new AprilTagLibrary.Builder();
        for (int id = MIN_TAG_ID; id <= MAX_TAG_ID; id++) {
            libBuilder.addTag(id, "Tag " + id, TAG_SIZE_INCHES, DistanceUnit.INCH);
        }

        aprilTag = new AprilTagProcessor.Builder()
                .setTagLibrary(libBuilder.build())
                .setTagFamily(AprilTagProcessor.TagFamily.TAG_36h11)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(aprilTag)
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .build();

        ElapsedTime timer = new ElapsedTime();
        double lastTime = 0;
        FrameData framedata = new FrameData(telemetry);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {
            double deltaTime = timer.seconds() - lastTime;
            lastTime = timer.seconds();
            framedata.update(deltaTime);

            if (gamepad1.x) {
                turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                turret.setTargetPosition(0);
                turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                targetTicks = 0;
                smoothBearing = 0;
            }

            // Show every tag the camera sees
            List<AprilTagDetection> detections = aprilTag.getDetections();
            telemetry.addData("# Tags seen", detections.size());
            for (AprilTagDetection d : detections) {
                if (d.ftcPose != null) {
                    telemetry.addLine(String.format("ID %d | range %.1f in | bearing %.1f deg",
                            d.id, d.ftcPose.range, d.ftcPose.bearing));
                } else {
                    telemetry.addLine("ID " + d.id + " | no pose data");
                }
            }

            // Pick the target angle from the tag's bearing
            AprilTagDetection tag = findClosestTag(detections);
            if (tag != null) {
                smoothBearing = 0.7 * smoothBearing + 0.3 * tag.ftcPose.bearing;
                double desiredDeg = BEARING_SIGN * smoothBearing + CAMERA_OFFSET_DEG;
                desiredDeg = Range.clip(desiredDeg, -MAX_TARGET_DEG, MAX_TARGET_DEG);
                int newTarget = (int) Math.round(desiredDeg * TICKS_PER_DEGREE);
                if (Math.abs(newTarget - targetTicks) >= 2) {   // ignore 1-tick flicker
                    targetTicks = newTarget;
                }
                telemetry.addData("Tracking tag", tag.id);
            } else {
                telemetry.addLine("No target tag (holding last target)");
            }

            // Controller: speed is proportional to remaining distance, so it slows as it arrives
            int currentTicks = turret.getCurrentPosition();
            turret.setTargetPosition(targetTicks);
            turret.setPower(MOVE_POWER);

            telemetry.addData("Bearing (smoothed)", "%.1f", smoothBearing);
            telemetry.addData("Target / Current deg", String.format("%.1f / %.1f",
                    targetTicks / TICKS_PER_DEGREE, currentTicks / TICKS_PER_DEGREE));
            telemetry.addData("Target / Current ticks", targetTicks + " / " + currentTicks);
            telemetry.addData("Locked ID", lockedId);
            telemetry.addData("Raw bearing", tag != null ? String.format("%.1f", tag.ftcPose.bearing) : "no tag");
            telemetry.addData("Smoothed / Target deg", String.format("%.1f / %.1f", smoothBearing, targetTicks / TICKS_PER_DEGREE));
            telemetry.addData("Mode", turret.getMode());
            telemetry.update();   // only one update per loop
        }

        turret.setVelocity(0);
        if (visionPortal != null) {
            visionPortal.close();
        }
    }

    // Keeps tracking the same tag once locked, so it won't flip between the two on the board
    private AprilTagDetection findClosestTag(List<AprilTagDetection> detections) {
        if (lockedId != -1) {
            for (AprilTagDetection d : detections) {
                if (d.id == lockedId && d.ftcPose != null) return d;
            }
        }
        AprilTagDetection best = null;
        for (AprilTagDetection d : detections) {
            if (d.ftcPose == null) continue;
            if (d.id < MIN_TAG_ID || d.id > MAX_TAG_ID) continue;
            if (best == null || d.ftcPose.range < best.ftcPose.range) best = d;
        }
        lockedId = (best != null) ? best.id : -1;
        return best;
    }
}