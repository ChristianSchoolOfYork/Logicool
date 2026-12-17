package org.firstinspires.ftc.teamcode.utilities;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class AprilTagReader {

    private AprilTagProcessor _tagProcessor;

    private Telemetry _telemetry;

    private int readCalls;

    public AprilTagReader(AprilTagProcessor aprilTagProcessor, Telemetry telemetry) {
        _tagProcessor = aprilTagProcessor;
        _telemetry = telemetry;
    }

    public List<AprilTagClusterDetection> ReadTags()
    {
        List<AprilTagDetection> currentDetections = _tagProcessor.getDetections();
        _telemetry.addData("# AprilTags Detected", currentDetections.size());

        List<AprilTagClusterDetection> clusterDetections = new ArrayList<>();

        // Step through the list of detections and display info for each one.
        for (AprilTagDetection detection : currentDetections) {


            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection clusterDet = (AprilTagClusterDetection) detection;

                if (clusterDet.metadata != null) {
                    _telemetry.addLine(String.format( Locale.getDefault(), "\n==== (Cluster Name) %s", clusterDet.metadata.name));
                    _telemetry.addLine(String.format( Locale.getDefault(), "Robot XYZ %6.1f %6.1f %6.1f  (inch)",
                            detection.robotPose.getPosition().x,
                            detection.robotPose.getPosition().y,
                            detection.robotPose.getPosition().z));

                    _telemetry.addLine(String.format( Locale.getDefault(), "Robot PRY  %6.1f  %6.1f  %6.1f  (deg)",
                            detection.robotPose.getOrientation().getPitch(AngleUnit.DEGREES),
                            detection.robotPose.getOrientation().getRoll(AngleUnit.DEGREES),
                            detection.robotPose.getOrientation().getYaw(AngleUnit.DEGREES)));
                    //add "Key" information to telemetry
                    _telemetry.addLine("\nkey:\nXYZ = X (Right), Y (Forward), Z (Up) dist.");
                    _telemetry.addLine("PRY = Pitch, Roll & Yaw (XYZ Rotation)");
                    clusterDetections.add(clusterDet);
                } else {
                    _telemetry.addLine(String.format( Locale.getDefault(), "\n==== (ID) Unknown Cluster Detected"));
                }
            }
        }   // end for() loop
        return clusterDetections;
    }
}
