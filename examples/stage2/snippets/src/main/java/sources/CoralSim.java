/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import static org.wpilib.units.Units.*;

import java.util.function.Supplier;
import org.wpilib.math.geometry.*;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.Voltage;

public class CoralSim {
  public CoralSim(
      Supplier<Pose2d> drivePoseSupplier,
      Supplier<Distance> elevatorHeightSupplier,
      Supplier<Angle> armAngleSupplier,
      Supplier<Voltage> clawVoltageSupplier,
      Supplier<Angle> intakeAngleSupplier,
      Supplier<Voltage> intakeVoltageSupplier,
      Supplier<Voltage> indexerVoltageSupplier) {}
}
