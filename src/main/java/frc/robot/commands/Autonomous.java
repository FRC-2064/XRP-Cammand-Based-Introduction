package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import frc.robot.Constants.AutoConstants;
import frc.robot.subsystems.Drivetrain;
import frc.robot.subsystems.Intake;
import frc.robot.subsystems.Shooter;
import java.util.function.DoubleSupplier;

public class Autonomous extends SequentialCommandGroup {

  /** Option 1: Drive straight & Shoot (No intake). */
  public Autonomous(
      double distanceInches,
      double driveSpeed,
      Drivetrain drivetrain,
      Shooter shooter) {
    this(distanceInches, driveSpeed, false, 0.0, drivetrain, null, shooter);
  }

  /** Option 2: Drive (with optional intake), Turn, and Shoot. */
  public Autonomous(
      double distanceInches,
      double driveSpeed,
      boolean useIntake,
      double turnDegrees,
      Drivetrain drivetrain,
      Intake intake,
      Shooter shooter) {

    DoubleSupplier distanceSupplier = drivetrain::getAverageDistanceInches;
    double signedSpeed = Math.copySign(Math.abs(driveSpeed), distanceInches);

    // Step 0: Reset encoders & gyro at auto start
    addCommands(
        drivetrain.runOnce(() -> {
          drivetrain.resetEncoders();
          drivetrain.resetGyro();
        })
    );

    // Step 1: Drive distance (positive = forward), running intake until drive finishes if enabled
    Command driveStep = drivetrain.driveStraightCommand(signedSpeed)
        .until(() -> Math.abs(distanceSupplier.getAsDouble()) >= Math.abs(distanceInches));

    if (useIntake && intake != null) {
      addCommands(
          Commands.deadline(driveStep, intake.intakeCommand())
              .withTimeout(AutoConstants.DRIVE_TIMEOUT_SECONDS)
      );
    } else {
      addCommands(driveStep.withTimeout(AutoConstants.DRIVE_TIMEOUT_SECONDS));
    }

    // Step 2: Ensure drive is stopped and intake is stowed
    addCommands(drivetrain.runOnce(drivetrain::stop));
    if (useIntake && intake != null) {
      addCommands(
          intake.runOnce(() -> {
            intake.stowArm();
            intake.stopWheels();
          })
      );
    }

    // Step 3: Turn toward target using gyro angle Z (positive = CCW / left, negative = CW / right)
    if (Math.abs(turnDegrees) > 1.0) {
      addCommands(drivetrain.turnDegreesCommand(turnDegrees));
    }

    // Step 4: Shoot (Spin up -> Gate Open -> Fire -> Stop)
    addCommands(
        shooter.fireCommand().withTimeout(AutoConstants.SHOOT_DURATION_SECONDS),
        Commands.runOnce(() -> {
          drivetrain.stop();
          shooter.stop();
          if (intake != null) {
            intake.stopWheels();
          }
        }, drivetrain, shooter)
    );
  }
}