/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.simulation;

import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkMax;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.util.Units;
import org.wpilib.simulation.FlywheelSim;

public class ClawSim {

  private final SparkMaxSim motorSim;

  private final FlywheelSim sim;

  private final double GEAR_RATIO = (18.0 / 12.0) * (54.0 / 18.0) * (22.0 / 18.0) * (22.0 / 18.0);
  private final double J = 0.00001;
  private final double BUS_VOLTAGE = 12;

  public ClawSim(SparkMax motor) {
    DCMotor gearbox = DCMotor.getNEO(1);
    motorSim = new SparkMaxSim(motor, gearbox);

    sim = new FlywheelSim(Models.flywheelFromPhysicalConstants(gearbox, J, GEAR_RATIO), gearbox);
  }

  public void periodic() {
    sim.setInputVoltage(motorSim.getAppliedOutput() * BUS_VOLTAGE);
    sim.update(0.02);

    double motorVelocity =
        Units.radiansToRotations(sim.getAngularVelocity()) * GEAR_RATIO * 60; // RPM
    motorSim.iterate(motorVelocity, BUS_VOLTAGE, 0.02);
  }
}
