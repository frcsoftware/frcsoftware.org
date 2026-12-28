/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.simulation;

import static org.wpilib.units.Units.*;

import com.revrobotics.sim.REVPlant;
import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkMax;
import org.wpilib.math.system.DCMotor;
import org.wpilib.units.measure.MomentOfInertia;

public class ClawSim {

  private final SparkMaxSim motorSim;

  private final double GEAR_RATIO = (18.0 / 12.0) * (54.0 / 18.0) * (22.0 / 18.0) * (22.0 / 18.0);
  private final MomentOfInertia J = KilogramSquareMeters.of(0.00001);

  public ClawSim(SparkMax motor) {
    motorSim = new SparkMaxSim(motor, DCMotor.getNeo(1));
    motorSim.setPlant(REVPlant.flywheel(J, GEAR_RATIO));
  }
}
