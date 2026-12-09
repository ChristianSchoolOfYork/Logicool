package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Turret Repeatability Test")
public class TurretTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        DcMotorEx turret = hardwareMap.get(DcMotorEx.class, "motor");
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setTargetPosition(0);
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        final double TICKS_PER_DEGREE = 0.535;   // use your current value
        int target = 0;

        waitForStart();
        while (opModeIsActive()) {
            if (gamepad1.dpad_right) target = (int) (90 * TICKS_PER_DEGREE);
            if (gamepad1.dpad_left)  target = (int) (-90 * TICKS_PER_DEGREE);
            if (gamepad1.dpad_up)    target = 48;

            turret.setTargetPosition(target);
            turret.setPower(0.3);

            telemetry.addData("Target / Current", target + " / " + turret.getCurrentPosition());
            telemetry.addLine("dpad right = +90, left = -90, up = center");
            telemetry.update();
        }
    }
}
