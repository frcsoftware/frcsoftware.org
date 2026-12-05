/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import static org.wpilib.units.Units.*;

import org.wpilib.framework.OpModeRobot;

public class Robot extends OpModeRobot {

  public final Drive drive = new Drive();
  public final Superstructure superstructure = new Superstructure();
  public final Claw claw = new Claw();
  // [RobotVisualization]
  public final RobotVisualization robotVisualization =
      new RobotVisualization(superstructure::getElevatorPosition, Rotations::zero, Rotations::zero);
  // [/RobotVisualization]

  // [CoralSim]
  public final CoralSim coralSim =
      new CoralSim(
          drive::getPose,
          superstructure::getElevatorPosition,
          superstructure::getArmPosition,
          claw::getAppliedVoltage,
          Rotations::zero,
          Volts::zero,
          Volts::zero);
  // [/CoralSim]
}
