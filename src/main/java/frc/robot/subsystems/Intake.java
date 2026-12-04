package frc.robot.subsystems;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.xrp.XRPMotor;
import edu.wpi.first.wpilibj.xrp.XRPServo;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.IntakeConstants;

public class Intake extends SubsystemBase {

    private final XRPMotor intakeMotor = new XRPMotor(IntakeConstants.INTAKE_MOTOR);
    private final XRPServo armServo = new XRPServo(IntakeConstants.ARM_SERVO);

    private boolean armDeployed = false;
    private boolean wheelsRunning = false;

    public Intake() {
        intakeMotor.setInverted(false);
        stowArm();
        stopWheels();
    }

    public void setArmAngle(double degrees) {
        armServo.setAngle(MathUtil.clamp(degrees, IntakeConstants.ARM_MIN_ANGLE, IntakeConstants.ARM_MAX_ANGLE));
    }

    public void deployArm() {
        setArmAngle(IntakeConstants.ARM_DEPLOYED_ANGLE);
        armDeployed = true;
    }

    public void stowArm() {
        setArmAngle(IntakeConstants.ARM_STOWED_ANGLE);
        armDeployed = false;
    }

    public void runWheels() {
        intakeMotor.set(IntakeConstants.INTAKE_POWER);
        wheelsRunning = true;
    }

    public void stopWheels() {
        intakeMotor.set(0.0);
        wheelsRunning = false;
    }

    public Command intakeCommand() {
        return startEnd(
            () -> {
                deployArm();
                runWheels();
            },
            () -> {
                stowArm();
                stopWheels();
            }
        );
    }

    public Command armDeployCommand() {
        return startEnd(this::deployArm, this::stowArm);
    }

    @Override
    public void periodic() {
        SmartDashboard.putBoolean("Intake/Arm Deployed", armDeployed);
        SmartDashboard.putBoolean("Intake/Wheels Running", wheelsRunning);
    }
}