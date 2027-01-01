/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.opmode;

import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.Rotations;

import first.robot.Poses;
import first.robot.Robot;
import first.robot.mechanisms.*;
import first.robot.simulation.CoralSim;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

@Utility
public class ElevatorArmPoseTuning extends PeriodicOpMode {

  public ElevatorArmPoseTuning(Robot robot) {
    // [Controller]
    CommandXboxController controller = new CommandXboxController(0);
    // [/Controller]

    // [DriveCommand]
    robot.drive.setDefaultCommand(robot.drive.getDriveCommand(controller));
    // [/DriveCommand]

    // [Tunables]
    TunableDouble elevatorPositionTunable = Tunables.addDouble("Elevator Setpoint", 0);
    TunableDouble armPositionTunable = Tunables.addDouble("Arm Setpoint", 0);
    // [/Tunables]

    // [SetPosition]
    controller
        .a()
        .onTrue(
            robot
                .superstructure
                .run(
                    (coroutine) -> {
                      coroutine.fork(
                          robot.superstructure.setPosition(
                              Meters.of(Math.clamp(elevatorPositionTunable.get(), -0, 1.347)),
                              Rotations.of(Math.clamp(armPositionTunable.get(), -1.5, 0))));
                    })
                .named("Set Superstructure Position from Tunables"));
    // [/SetPosition]

    // [AutoAlign]
    controller
        .leftBumper()
        .whileTrue(
            new Drive.AutoAlignCommand(
                    robot.drive, Poses.BLUE_REEF_A)
                .withRunContinuously(true));
    // [/AutoAlign]

    // [CoralSim]
    robot.coralSim.setState(CoralSim.CoralState.CLAW);
    // [/CoralSim]
  }

  @Override
  public void close() {
    Tunables.remove("Elevator Setpoint");
    Tunables.remove("Arm Setpoint");
  }
}
