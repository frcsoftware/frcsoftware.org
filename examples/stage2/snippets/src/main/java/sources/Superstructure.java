/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import static org.wpilib.units.Units.*;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;

public class Superstructure implements Mechanism {

  private final Elevator elevator = new Elevator();
  private final Arm arm = new Arm();

  private final TelemetryTable table = Telemetry.getTable("Superstructure");

  // [Periodic]
  public void periodic() {
    elevator.periodic();

    table.log("Active Commands", getRunningCommands().toString());
  }

  // [/Periodic]

  // [SetPosition]
  public Command setPosition(Distance elevatorPosition, Angle armPosition) {
    return run((coroutine) -> {
          elevator.setPosition(elevatorPosition);
          arm.setPosition(armPosition);
          coroutine.park();
        })
        .named("Set Position");
  }

  // [/SetPosition]

  // [PositionsBlank]
  public enum Positions {
    POSITION1(Meters.of(0), Rotations.of(-0.75));

    private final Distance elevatorSetpoint;
    private final Angle armSetpoint;

    Positions(Distance elevatorSetpoint, Angle armSetpoint) {
      this.elevatorSetpoint = elevatorSetpoint;
      this.armSetpoint = armSetpoint;
    }
  }

  // [/PositionsBlank]

  public Distance getElevatorPosition() {
    return Meters.zero();
  }

  public Angle getArmPosition() {
    return Rotations.zero();
  }
}
