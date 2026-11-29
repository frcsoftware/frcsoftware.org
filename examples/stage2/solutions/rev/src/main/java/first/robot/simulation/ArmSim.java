/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.simulation;

import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkMax;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.util.Units;
import org.wpilib.simulation.SingleJointedArmSim;

public class ArmSim {

  private final SparkMaxSim motorSim;

  private final SingleJointedArmSim sim;

  private final double GEAR_RATIO =
      (56.0 / 16.0) * (84.0 / 10.0); // Two stage, 56:16, 84:10 reductions
  private final double J = SingleJointedArmSim.estimateMOI(Units.inchesToMeters(30.4), 3.6);
  private final double ARM_LENGTH = Units.inchesToMeters(30.4);
  private final double MAX_ANGLE = 0;
  private final double MIN_ANGLE = -1.5 * Math.PI * 2;
  private final double BUS_VOLTAGE = 12;

  public ArmSim(SparkMax motor) {
    DCMotor gearbox = DCMotor.getNEO(1);
    motorSim = new SparkMaxSim(motor, gearbox);

    sim =
        new SingleJointedArmSim(
            gearbox, GEAR_RATIO, J, ARM_LENGTH, MIN_ANGLE, MAX_ANGLE, true, -Math.PI * 1.5);

    motorSim.setPosition(getMotorPosition());
  }

  public void periodic() {
    sim.setInputVoltage(motorSim.getAppliedOutput() * BUS_VOLTAGE);
    sim.update(0.02);

    double motorVelocity = sim.getVelocity() / (Math.PI * 2) * GEAR_RATIO * 60; // RPM
    motorSim.iterate(motorVelocity, BUS_VOLTAGE, 0.02);
    motorSim.setPosition(getMotorPosition());
  }

  /**
   * @return the arm angle, in motor rotations
   */
  private double getMotorPosition() {
    return sim.getAngle() / (Math.PI * 2) * GEAR_RATIO;
  }
}
