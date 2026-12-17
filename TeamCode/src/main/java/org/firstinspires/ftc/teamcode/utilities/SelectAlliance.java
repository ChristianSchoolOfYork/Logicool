package org.firstinspires.ftc.teamcode.utilities;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
/*
-- Josiah (12/14/26) [Created class] -- This will allow us to be able to set what alliance we are on,
    which tells the Tag Tracker which alliance to aim towards.
 */

@SuppressWarnings("unused")
@TeleOp
public class SelectAlliance extends LinearOpMode {

    @Override
    public void runOpMode(){
        Boolean redSelected = (Boolean) blackboard.getOrDefault("alliance",true);
        redSelected = redSelected == null || redSelected;
        boolean wasPressed = false;
        while (opModeIsActive()) {
            if (redSelected){
                telemetry.addLine(">Red Alliance\n Blue Alliance");
                telemetry.update();
            } else{
                telemetry.addLine(" Red Alliance\n>Blue Alliance");
                telemetry.update();
            }

            if (!wasPressed && gamepad1.a){
                redSelected = !redSelected;
                wasPressed = true;
            } else {
                wasPressed = false;
            }
        }
        blackboard.put("alliance", redSelected);

    }
}
