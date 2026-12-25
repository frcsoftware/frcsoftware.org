/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import static org.wpilib.units.Units.*;

public class Robot2 {

  public final Drive drive = new Drive();
  public final Superstructure superstructure = new Superstructure();
  public final Claw claw = new Claw();

  // [RobotVisualization]
  public final RobotVisualization robotVisualization =
      new RobotVisualization(
          superstructure::getElevatorPosition, superstructure::getArmPosition, Rotations::zero);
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
