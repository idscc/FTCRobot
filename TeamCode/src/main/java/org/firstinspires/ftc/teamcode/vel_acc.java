package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "Encoder Velocity Display :p :p", group = "Linear Opmode")
public class vel_acc extends LinearOpMode {

    private DcMotorEx motorLeft;
    private DcMotorEx motorRight;
    private ElapsedTime runtime = new ElapsedTime();

    // ✅ FIX #4: Moved constants outside the loop — declared as static final
    private static final double TICKS_PER_REV = 537.7;  // GoBILDA 5203 Yellow Jacket
    private static final double WHEEL_DIAMETER = 4.0;    // inches
    private static final double WHEEL_CIRCUMFERENCE = Math.PI * WHEEL_DIAMETER;


    private double lastVelocity = 0;
    private double lastTime = 0;
    private double acceleration = 0;

    // ✅ FIX #3: Replaced unreliable `lastTime > 0` guard with an explicit boolean flag
    private boolean firstIteration = true;

    //
    @Override
    public void runOpMode() {

        // Make sure these names EXACTLY match your Robot Configuration
        motorLeft = hardwareMap.get(DcMotorEx.class, "left");
        motorRight = hardwareMap.get(DcMotorEx.class, "right");

        // ✅ FIX #1: Reverse the right motor for correct differential drive direction
        motorLeft.setDirection(DcMotor.Direction.FORWARD);
        motorRight.setDirection(DcMotor.Direction.REVERSE);

        motorLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        motorLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addLine("Initialized — Waiting for Start...");
        telemetry.update();

        waitForStart();
        runtime.reset();

        while (opModeIsActive()) {
            // ✅ FIX #2: Added tank-drive gamepad control so motors actually spin
            //           Left stick Y  → left motor | Right stick Y → right motor
            double leftPower = -gamepad1.left_stick_y;   // Negated: stick up = positive
            double rightPower = -gamepad1.left_stick_y;

            motorLeft.setPower(leftPower);
            motorRight.setPower(rightPower);

            // --- Velocity & Acceleration Calculation ---
            double leftVelocity = motorLeft.getVelocity();
            double rightVelocity = motorRight.getVelocity();
            double avgVelocity = (leftVelocity + rightVelocity) / 2.0;

            double currentTime = runtime.seconds();

            // ✅ FIX #3: Use explicit boolean flag — guaranteed to work regardless of timer value
            if (!firstIteration) {
                double deltaTime = currentTime - lastTime;

                // Prevent divide-by-zero or stale-sample spikes
                if (deltaTime > 0.0001) {
                    acceleration = (avgVelocity - lastVelocity) / deltaTime;
                }
            } else {
                firstIteration = false; // Clear the flag after the very first iteration
            }

            lastVelocity = avgVelocity;
            lastTime = currentTime;

            // --- Unit Conversion (ticks → inches) ---
            double velocityInchesPerSec =
                    (avgVelocity / TICKS_PER_REV) * WHEEL_CIRCUMFERENCE;

            double accelerationInchesPerSec2 =
                    (acceleration / TICKS_PER_REV) * WHEEL_CIRCUMFERENCE;
            // --- Telemetry Output ---
            telemetry.addData("Runtime (s)", "%.2f", currentTime);
            telemetry.addLine("--- Drive Input ---");
            telemetry.addData("Left Power", "%.2f", leftPower);
            telemetry.addData("Right Power", "%.2f", rightPower);
            telemetry.addLine("--- Encoder Readings ---");
            telemetry.addData("Left Encoder (ticks)", motorLeft.getCurrentPosition());
            telemetry.addData("Right Encoder (ticks)", motorRight.getCurrentPosition());
            telemetry.addLine("--- Velocity ---");
            telemetry.addData("Velocity (ticks/s)", "%.2f", avgVelocity);
            telemetry.addData("Velocity (in/s)", "%.2f", velocityInchesPerSec);
            telemetry.addLine("--- Acceleration ---");
            telemetry.addData("Acceleration (ticks/s²)", "%.4f", acceleration);
            telemetry.addData("Acceleration (in/s²)", "%.4f", accelerationInchesPerSec2);
            telemetry.update();

            sleep(100); // ~10 Hz loop rate
        }

        // Safe stop on exit
        motorLeft.setPower(0);
        motorRight.setPower(0);
    }
}
