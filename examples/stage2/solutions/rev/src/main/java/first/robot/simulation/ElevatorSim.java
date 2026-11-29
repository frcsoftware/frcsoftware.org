/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.simulation;

import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkMax;
import org.wpilib.math.system.DCMotor;

public class ElevatorSim {

  private final SparkMaxSim leaderSim;
  private final SparkMaxSim followerSim;

  private final org.wpilib.simulation.ElevatorSim sim;

  private final double GEAR_RATIO =
      (44.0 / 14.0) * (42.0 / 22.0); // Two stage, 14:44, 22:44 reductions
  private final double PULLEY_CIRCUMFERENCE =
      24 * 0.005; // Convert 24t pulley to circumference, in m
  private final double PULLEY_RADIUS = PULLEY_CIRCUMFERENCE / (2 * Math.PI);
  private final double CARRIAGE_MASS = 11.24; // kg
  private final double MAX_HEIGHT = 1.347; // m
  private final double BUS_VOLTAGE = 12;

  public ElevatorSim(SparkMax leader, SparkMax follower) {
    leaderSim = new SparkMaxSim(leader, DCMotor.getNEO(1));
    followerSim = new SparkMaxSim(follower, DCMotor.getNEO(1));

    sim =
        new org.wpilib.simulation.ElevatorSim(
            DCMotor.getNEO(2), GEAR_RATIO, CARRIAGE_MASS, PULLEY_RADIUS, 0, MAX_HEIGHT, true, 0);
  }

  public void periodic() {
    sim.setInputVoltage(leaderSim.getAppliedOutput() * BUS_VOLTAGE);
    sim.update(0.02);

    double motorPosition = sim.getPosition() / PULLEY_CIRCUMFERENCE * GEAR_RATIO;
    double motorVelocity = sim.getVelocity() / PULLEY_CIRCUMFERENCE * GEAR_RATIO * 60; // RPM

    leaderSim.iterate(motorVelocity, BUS_VOLTAGE, 0.02);
    followerSim.iterate(motorVelocity, BUS_VOLTAGE, 0.02);
    leaderSim.setPosition(motorPosition);
    followerSim.setPosition(motorPosition);
  }
}
