/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.opmode;

import static org.wpilib.units.Units.*;
import static org.wpilib.units.Units.Meters;

import first.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

@Utility
public class ArmTest extends PeriodicOpMode {
  public ArmTest(Robot robot) {
    CommandXboxController controller = new CommandXboxController(0);

    TunableDouble voltageTunable = Tunables.addDouble("Arm Voltage", 0);

    controller
        .leftBumper()
        .whileTrue(
            Command.noRequirements(
                    (coroutine -> {
                      while (true) {
                        coroutine.fork(
                            robot.superstructure.setArmVoltage(
                                Volts.of(-controller.getLeftY() * 6)));
                        coroutine.yield();
                      }
                    }))
                .named("Joystick Arm Voltage Control"));

    controller.leftBumper().onFalse(robot.superstructure.setArmVoltage(Volts.zero()));

    controller
        .rightBumper()
        .onTrue(
            Command.noRequirements(
                    (coroutine -> {
                      coroutine.fork(
                          robot.superstructure.setArmVoltage(Volts.of(voltageTunable.get())));
                    }))
                .named("Set Arm Voltage from Tunable"));

    controller.a().onTrue(robot.superstructure.setArmPosition(Rotations.of(0)));
    controller.b().onTrue(robot.superstructure.setArmPosition(Rotations.of(-0.5)));
    controller.x().onTrue(robot.superstructure.setArmPosition(Rotations.of(-0.25)));
    controller.y().onTrue(robot.superstructure.setArmPosition(Rotations.of(-0.75)));

    // [ElevatorPosition]
    RobotModeTriggers.utility().onTrue(robot.superstructure.setElevatorPosition(Meters.of(1)));
    // [/ElevatorPosition]
  }

  // TODO: Remove the close method once we get on wpilib beta 1

  @Override
  public void close() {
    Tunables.remove("Arm Voltage");
  }
}
