# XRP Command-Based Robot

WPILib command-based Java code for an XRP robot with a tank drivetrain, servo-deployed intake, and flywheel + servo-gate shooter.

## Running the Robot

1. Ensure the XRP IP address matches `HALSIMXRP_HOST` in `build.gradle` (currently `10.20.64.21`).
2. Connect a PS4 controller on Driver Station USB port `0`.
3. Launch simulation / XRP client:
   ```bash
   ./gradlew simulateJava
   ```
4. Enable **Teleoperated** or **Autonomous** in the WPILib Simulation GUI / Driver Station.

---

## Controls (PS4 Controller — Port 0)

| Input | Action |
|---|---|
| **Left Stick Y** | Left drivetrain wheel (tank drive, forward = up) |
| **Right Stick Y** | Right drivetrain wheel (tank drive, forward = up) |
| **Hold Circle** | Slow mode (`40%` drive speed) |
| **Hold Cross** | Drive straight forward (`50%` speed) with gyro heading hold |
| **Hold L1** | Deploy intake arm (`120°`) and run intake wheels (`100%`); stows (`30°`) and stops on release |
| **Hold Square** | Deploy intake arm only (no wheels); stows on release |
| **Hold R1** | Fire sequence: closes gate, spins flywheel to selected preset, waits `1.5s`, then opens gate; stops flywheel & closes gate on release |
| **D-Pad Up** | Next shooter speed preset (`60% → 70% → 80% → 90% → 100%`) — works while firing or disabled |
| **D-Pad Down** | Previous shooter speed preset — works while firing or disabled |

---

## Autonomous Routines

Select the routine from SmartDashboard under **`Auto Routine`** before enabling Autonomous:

1. **1. Drive 24 in & Shoot** *(Default)*
   - Resets encoders & gyro.
   - Drives straight forward `24 in` at `50%` speed (with `4.0s` safety timeout).
   - Runs the shooter fire sequence for `3.0s` (`1.5s` spin-up + `1.5s` gate open), then stops all subsystems.
2. **2. Intake + Turn 90° + Shoot**
   - Resets encoders & gyro.
   - Drives forward `24 in` at `40%` speed while deploying and running the intake; immediately stops & stows the intake when `24 in` is reached (or after `4.0s` timeout).
   - Turns `90°` counter-clockwise (left) using the gyro (within `±3°` or `2.5s` timeout).
   - Fires for `3.0s`, then stops all subsystems.
3. **3. Do Nothing**
   - No movement or subsystem actions.

---

## Hardware Port Map (`Constants.java`)

| Mechanism | XRP Port / Channel | Notes |
|---|---|---|
| Left Drive Motor | Motor `0` | Not inverted |
| Right Drive Motor | Motor `3` | Inverted (`true`) |
| Left Drive Encoder | DIO `4, 5` | 60 mm wheel, 585.6 ticks/rev |
| Right Drive Encoder | DIO `10, 11` | Toggle `RIGHT_ENCODER_REVERSED` if sign disagrees with left |
| Intake Motor | Motor `1` | `100%` power when active |
| Intake Arm Servo | Servo `1` (ch `4`) | Stowed: `30°`, Deployed: `120°` |
| Shooter Flywheel | Motor `2` | Drives MOSFET on physical Motor 3 header |
| Shooter Gate Servo | Servo `2` (ch `5`) | Closed: `70°`, Open: `130°` (live-tunable via Preferences) |

---

## SmartDashboard Telemetry & Live Tuning

- **Drivetrain:** `Drive/Left Inches`, `Drive/Right Inches`, `Drive/Average Inches`, `Drive/Gyro Z Deg`
- **Intake:** `Intake/Arm Deployed`, `Intake/Wheels Running`
- **Shooter:** `Shooter/Preset Speed %`, `Shooter/Output %`, `Shooter/Flywheel On`, `Shooter/Gate Open`
- **Preferences (live-tunable without redeploying):**
  - `Shooter/GateOpenAngle` (default `130.0`)
  - `Shooter/GateClosedAngle` (default `70.0`)

---

## Project Structure

- `src/main/java/frc/robot/Main.java` — Program entry point.
- `src/main/java/frc/robot/Robot.java` — TimedRobot lifecycle; runs `CommandScheduler` and stops subsystems on disable.
- `src/main/java/frc/robot/RobotContainer.java` — Subsystem wiring, PS4 button bindings, and autonomous chooser.
- `src/main/java/frc/robot/Constants.java` — All ports, angles, speeds, gains, and timeouts (`OperatorConstants`, `DriveConstants`, `AutoConstants`, `IntakeConstants`, `ShooterConstants`).
- `src/main/java/frc/robot/subsystems/Drivetrain.java` — Tank drive, gyro drive-straight, gyro turn-to-angle, encoders, and gyro telemetry.
- `src/main/java/frc/robot/subsystems/Intake.java` — Intake wheels and arm servo control + telemetry.
- `src/main/java/frc/robot/subsystems/Shooter.java` — Flywheel, gate servo, speed presets, and fire sequence + telemetry.
- `src/main/java/frc/robot/commands/Autonomous.java` — Configurable autonomous command group.
