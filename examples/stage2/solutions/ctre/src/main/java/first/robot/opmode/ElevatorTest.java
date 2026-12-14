/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.opmode;

import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.Volts;

import first.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

@Utility
public class ElevatorTest extends PeriodicOpMode {
  public ElevatorTest(Robot robot) {
    CommandXboxController controller = new CommandXboxController(0);

    // [TunableDouble]
    TunableDouble voltageTunable = Tunables.addDouble("Elevator Voltage", 0);
    // [/TunableDouble]

    // [JoystickVoltage]
    controller
        .leftBumper()
        .whileTrue(
            Command.noRequirements(
                    (coroutine -> {
                      while (true) {
                        coroutine.fork(
                            robot.superstructure.setElevatorVoltage(
                                Volts.of(-controller.getLeftY() * 6)));
                        coroutine.yield();
                      }
                    }))
                .named("Joystick Elevator Voltage Control"));
    // [/JoystickVoltage]

    // [ZeroVoltage]
    controller.leftBumper().onFalse(robot.superstructure.setElevatorVoltage(Volts.zero()));
    // [/ZeroVoltage]

    // [VoltageFromTunable]
    controller
        .rightBumper()
        .onTrue(
            Command.noRequirements(
                    (coroutine -> {
                      coroutine.fork(
                          robot.superstructure.setElevatorVoltage(Volts.of(voltageTunable.get())));
                    }))
                .named("Set Elevator Voltage from Tunable"));
    // [/VoltageFromTunable]

    // [PositionCommands]
    controller.a().onTrue(robot.superstructure.setElevatorPosition(Meters.of(0)));
    controller.b().onTrue(robot.superstructure.setElevatorPosition(Meters.of(1)));
    controller.x().onTrue(robot.superstructure.setElevatorPosition(Meters.of(0.25)));
    // [/PositionCommands]
  }

  // TODO: Remove the close method once we get on wpilib beta 1

  @Override
  public void close() {
    Tunables.remove("Joystick Elevator Voltage Control");
  }
}
