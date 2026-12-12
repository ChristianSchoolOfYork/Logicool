package org.firstinspires.ftc.teamcode.opmodes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.config.CameraConfiguration;
import org.firstinspires.ftc.teamcode.config.LogicoolConfiguration;
import org.firstinspires.ftc.teamcode.utilities.AprilTagReader;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

@TeleOp(name = "Test: AprilTag TagTracker", group = "Test OpModes")
public class TagTracker extends LinearOpMode {

    private AprilTagProcessor _aprilTag;
    private FtcDashboard _dashboard;
    private AprilTagReader _tagReader;

    private VisionPortal _visionPortal;

    @Override
    public void runOpMode() {
        _dashboard = FtcDashboard.getInstance();
        telemetry = new MultipleTelemetry(telemetry, _dashboard.getTelemetry());
        initializeTagProcessor();

        telemetry.addData("Status", "Waiting for start");
        telemetry.update();

        waitForStart();

        _dashboard.startCameraStream(_visionPortal,0);

        while(this.opModeIsActive())
        {
            _tagReader.ReadTags();

            telemetry.update();
        }
    }

    private void initializeTagProcessor()
    {
        AprilTagProcessor tagProcessor = new AprilTagProcessor.Builder()
                .setCameraPose(CameraConfiguration.CameraPosition, CameraConfiguration.CameraOrientation)
                .build();

        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(hardwareMap.get(WebcamName.class, LogicoolConfiguration.WebCamConfig));
        builder.addProcessor((tagProcessor));
        _visionPortal = builder.build();

        _tagReader = new AprilTagReader(tagProcessor, telemetry);
    }
}
