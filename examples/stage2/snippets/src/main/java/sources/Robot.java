/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import static org.wpilib.units.Units.*;

import org.wpilib.framework.OpModeRobot;

public class Robot extends OpModeRobot {

  public final Superstructure superstructure = new Superstructure();
  // [RobotVisualization]
  public final RobotVisualization robotVisualization =
      new RobotVisualization(superstructure::getElevatorPosition, Rotations::zero, Rotations::zero);
  // [/RobotVisualization]

}
