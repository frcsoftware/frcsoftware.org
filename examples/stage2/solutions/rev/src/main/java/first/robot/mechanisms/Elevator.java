/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.mechanisms;

import static org.wpilib.units.Units.*;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.FeedForwardConfig;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.Robot;
import first.robot.simulation.ElevatorSim;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.math.util.MathUtil;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.*;

public class Elevator {

  private static class Constants {
    static final int LEADER_ID = 20;
    static final int FOLLOWER_ID = 21;
    static final CANPort BUS = CANPort.CAN_S1;

    static final boolean LEADER_INVERSION = true;
    static final boolean FOLLOWER_OPPOSES_LEADER = true;

    static final double GEAR_RATIO =
        (44.0 / 14.0) * (42.0 / 22.0); // Two stage, 14:44, 22:44 reductions
    static final Distance PULLEY_CIRCUMFERENCE =
        Meters.of(24 * 0.005); // Convert 24t pulley to circumference, in m

    static final Distance MINIMUM_HEIGHT = Meters.zero();
    static final Distance MAXIMUM_HEIGHT = Meters.of(1.347);

    // The SPARK's PID output is a duty cycle [-1, 1] and its error is in motor rotations,
    // so PID gains in volts per pulley rotation are divided by this voltage and the gear ratio
    static final double NOMINAL_VOLTAGE = 12;

    // Gains in volts and pulley rotations
    static final double kS = 0;
    static final double kG = 0.294;
    static final double kP = 25;
    static final double kI = 0;
    static final double kD = 3.2;

    static final Distance POSITION_TOLERANCE = Meters.of(0.5);
  }

  private final SparkMax leader =
      new SparkMax(Constants.BUS, Constants.LEADER_ID, SparkLowLevel.MotorType.kBrushless);
  private final SparkMax follower =
      new SparkMax(Constants.BUS, Constants.FOLLOWER_ID, SparkLowLevel.MotorType.kBrushless);

  private final RelativeEncoder encoder = leader.getEncoder();
  private final SparkClosedLoopController controller = leader.getClosedLoopController();

  private final ElevatorSim sim = new ElevatorSim(leader, follower);

  private Distance setpoint = Meters.of(0);

  private final TelemetryTable table = Telemetry.getTable("Elevator");

  public Elevator() {
    double pidScale = 1 / (Constants.NOMINAL_VOLTAGE * Constants.GEAR_RATIO);

    SparkMaxConfig leaderConfiguration = new SparkMaxConfig();
    leaderConfiguration
        .idleMode(SparkBaseConfig.IdleMode.kBrake)
        .inverted(Constants.LEADER_INVERSION)
        .smartCurrentLimit(60);
    leaderConfiguration
        .closedLoop
        .p(Constants.kP * pidScale)
        .i(Constants.kI * pidScale)
        .d(Constants.kD * pidScale)
        .apply(new FeedForwardConfig().kS(Constants.kS).kG(Constants.kG));

    leader.configure(
        leaderConfiguration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    SparkMaxConfig followerConfiguration = new SparkMaxConfig();
    followerConfiguration
        .idleMode(SparkBaseConfig.IdleMode.kBrake)
        .smartCurrentLimit(60)
        .follow(leader, Constants.FOLLOWER_OPPOSES_LEADER);

    follower.configure(
        followerConfiguration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  public void periodic() {
    // Update simulation
    if (Robot.isSimulation()) {
      sim.periodic();
    }

    table.log("Applied Voltage", getAppliedVoltage());
    table.log("Position", getPosition());
    table.log("Velocity", getVelocity());
    table.log("At Setpoint", isAtSetpoint());
    table.log("Setpoint", getSetpoint());
  }

  /**
   * @param voltage the voltage to apply to the motors
   */
  public void setVoltage(Voltage voltage) {
    leader.setVoltage(voltage);
  }

  /**
   * @param position the position for the elevator to target, in meters
   */
  public void setPosition(Distance position) {
    position =
        Meters.of(
            Math.clamp(
                position.in(Meters),
                Constants.MINIMUM_HEIGHT.in(Meters),
                Constants.MAXIMUM_HEIGHT.in(Meters)));

    setpoint = position;
    controller.setSetpoint(
        position.div(Constants.PULLEY_CIRCUMFERENCE).in(Value) * Constants.GEAR_RATIO,
        SparkLowLevel.ControlType.kPosition);
  }

  /**
   * @return the position of the elevator, in meters
   */
  public Distance getPosition() {
    return Constants.PULLEY_CIRCUMFERENCE.times(encoder.getPosition().get() / Constants.GEAR_RATIO);
  }

  /**
   * @return the velocity of the elevator, in meters per second
   */
  public LinearVelocity getVelocity() {
    return MetersPerSecond.of(
        encoder.getVelocity().get()
            / 60
            / Constants.GEAR_RATIO
            * Constants.PULLEY_CIRCUMFERENCE.in(Meters));
  }

  /**
   * @return the current voltage being applied to the arm motor
   */
  public Voltage getAppliedVoltage() {
    return Volts.of(leader.getAppliedOutput().get() * leader.getBusVoltage().get());
  }

  public Distance getSetpoint() {
    return setpoint;
  }

  /**
   * @param position the position to compare against, in meters
   * @return whether the elevator is at that position
   */
  public boolean isAtPosition(Distance position) {
    return MathUtil.isNear(
        getPosition().in(Meters), position.in(Meters), Constants.POSITION_TOLERANCE.in(Meters));
  }

  /**
   * @return whether the elevator is at its current setpoint
   */
  public boolean isAtSetpoint() {
    return isAtPosition(getSetpoint());
  }
}
