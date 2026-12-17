package org.firstinspires.ftc.teamcode.opmodes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.config.CameraConfiguration;
import org.firstinspires.ftc.teamcode.config.LogicoolConfiguration;
import org.firstinspires.ftc.teamcode.utilities.AprilTagReader;
import org.firstinspires.ftc.teamcode.utilities.PID;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;


@TeleOp(name = "Test: AprilTag TagTracker", group = "Test OpModes")
public class TagTracker extends LinearOpMode {

    private AprilTagProcessor _aprilTag;
    private FtcDashboard _dashboard;
    private AprilTagReader _tagReader;

    private VisionPortal _visionPortal;

    private final double KP = 0;
    private final double KI = 0;
    private final double KD = 0;

    @Override
    public void runOpMode() {
        //Outputs
        _dashboard = FtcDashboard.getInstance();
        telemetry = new MultipleTelemetry(telemetry, _dashboard.getTelemetry());
        initializeTagProcessor();

        //init motor
        DcMotor turret = hardwareMap.get(DcMotor.class, "turret");

        //Alliance checking: True = Red Alliance, False = Blue Alliance
        Boolean alliance = (Boolean) blackboard.getOrDefault("Alliance","red");
        alliance = alliance == null || alliance;

        telemetry.addData("Status", "Waiting for start");
        telemetry.addData("Alliance",alliance ? "Red": "Blue");
        telemetry.update();

        waitForStart();

        _dashboard.startCameraStream(_visionPortal,0);

        if (alliance){
            red();
        } else {
            blue();
        }

    }

    private void red(){
        double bearing = 0;
        PID pid = new PID(KP,KI,KD, PID.Mode.USE_ERROR);
        double lastTime = getRuntime();
        double currentTime = lastTime;
        double dt = lastTime / currentTime;
        double pidOutput = 0;

        waitForStart();
        while(this.opModeIsActive())
        {
            lastTime = currentTime;
            currentTime = getRuntime();
            dt = lastTime / currentTime;


            List<AprilTagClusterDetection> hives = _tagReader.ReadTags();
            for (AprilTagClusterDetection cluster : hives){
                if (cluster.metadata.name.startsWith("B") || Math.abs(cluster.ftcPose.roll) > 90) continue;
                bearing = cluster.ftcPose.bearing;
            }


            if (bearing > 5 || bearing < -5){
                pidOutput = pid.getPID(dt, bearing, 0);
            }



            telemetry.update();
        }
    }

    private void blue(){
        while(this.opModeIsActive())
        {
            List<AprilTagClusterDetection> hives = _tagReader.ReadTags();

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
