/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import static org.wpilib.units.Units.*;

import java.util.function.Supplier;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;

public class RobotVisualization {

  public RobotVisualization(
      Supplier<Distance> elevatorHeightSupplier,
      Supplier<Angle> armAngleSupplier,
      Supplier<Angle> intakeAngleSupplier) {}
}
