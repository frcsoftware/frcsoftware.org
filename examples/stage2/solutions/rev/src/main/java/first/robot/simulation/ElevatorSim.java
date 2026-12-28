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
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.Mass;

public class ElevatorSim {

  private final SparkMaxSim leaderSim;
  private final SparkMaxSim followerSim;

  private final double GEAR_RATIO =
      (44.0 / 14.0) * (42.0 / 22.0); // Two stage, 14:44, 22:44 reductions
  private final double PULLEY_CIRCUMFERENCE =
      24 * 0.005; // Convert 24t pulley to circumference, in m
  private final Distance PULLEY_RADIUS = Meters.of(PULLEY_CIRCUMFERENCE / (2 * Math.PI));
  private final Mass CARRIAGE_MASS = Kilograms.of(11.24);
  private final Distance MAX_HEIGHT = Meters.of(1.347);

  public ElevatorSim(SparkMax leader, SparkMax follower) {
    leaderSim = new SparkMaxSim(leader, DCMotor.getNeo(1));
    followerSim = new SparkMaxSim(follower, DCMotor.getNeo(1));

    // REVPlant runs per device (1 motor each), so divide the carriage mass across the 2 motors
    // driving the elevator and disable the follower's independent plant.
    leaderSim.setPlant(
        REVPlant.elevator(
            CARRIAGE_MASS.div(2.0), PULLEY_RADIUS, GEAR_RATIO, Meters.zero(), MAX_HEIGHT));
    followerSim.setPlant(REVPlant.none());
  }
}
