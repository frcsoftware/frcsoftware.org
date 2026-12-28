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
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.Mass;

public class ArmSim {

  private final SparkMaxSim motorSim;

  private final double GEAR_RATIO =
      (56.0 / 16.0) * (84.0 / 10.0); // Two stage, 56:16, 84:10 reductions
  private final Mass ARM_MASS = Kilograms.of(3.6);
  private final Distance ARM_LENGTH = Inches.of(30.4);
  private final Angle MIN_ANGLE = Rotations.of(-1.0);
  private final Angle MAX_ANGLE = Rotations.zero();
  private final Angle INITIAL_ANGLE = Rotations.of(-0.75);

  public ArmSim(SparkMax motor) {
    motorSim = new SparkMaxSim(motor, DCMotor.getNeo(1));
    motorSim.setPlant(REVPlant.arm(ARM_MASS, ARM_LENGTH, GEAR_RATIO, MIN_ANGLE, MAX_ANGLE));
    motorSim.getRelativeEncoderSim().setPosition(INITIAL_ANGLE.in(Rotations) * GEAR_RATIO);
  }
}
