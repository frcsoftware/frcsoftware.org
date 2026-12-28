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
import com.revrobotics.spark.*;
import com.revrobotics.spark.config.FeedForwardConfig;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.Robot;
import first.robot.simulation.ArmSim;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.math.util.MathUtil;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Voltage;

public class Arm {

  private static class Constants {
    static final int MOTOR_ID = 22;
    static final CANPort BUS = CANPort.CAN_S1;

    static final boolean MOTOR_INVERSION = false;

    static final SparkBaseConfig.IdleMode NEUTRAL_MODE = SparkBaseConfig.IdleMode.kBrake;

    static final double GEAR_RATIO =
        (56.0 / 16.0) * (84.0 / 10.0); // Two stage, 56:16, 84:10 reductions

    static final Angle MINIMUM_ANGLE = Rotations.of(-1);
    static final Angle MAXIMUM_ANGLE = Rotations.zero();

    // The SPARK's PID output is a duty cycle [-1, 1] and its error is in motor rotations,
    // so PID gains in volts per arm rotation are divided by this voltage and the gear ratio
    static final double NOMINAL_VOLTAGE = 12;

    // Gains in volts and arm rotations
    static final double kS = 0;
    static final double kG = 0.78; // 0.756
    static final double kP = 40;
    static final double kI = 0;
    static final double kD = 6;

    static final Angle POSITION_TOLERANCE = Degrees.of(3);
  }

  private final SparkMax motor =
      new SparkMax(Constants.BUS, Constants.MOTOR_ID, SparkLowLevel.MotorType.kBrushless);
  private final RelativeEncoder encoder = motor.getEncoder();
  private final SparkClosedLoopController controller = motor.getClosedLoopController();
  private final ArmSim sim = new ArmSim(motor);
  private final TelemetryTable table = Telemetry.getTable("Arm");

  private Angle setpoint = Rotations.of(0);

  public Arm() {
    double pidScale = 1 / (Constants.NOMINAL_VOLTAGE * Constants.GEAR_RATIO);

    SparkMaxConfig configuration = new SparkMaxConfig();
    configuration
        .closedLoop
        .p(Constants.kP * pidScale)
        .i(Constants.kI * pidScale)
        .d(Constants.kD * pidScale)
        .apply(
            new FeedForwardConfig()
                .kS(Constants.kS)
                .kCos(Constants.kG)
                .kCosRatio(1 / Constants.GEAR_RATIO));
    configuration
        .idleMode(Constants.NEUTRAL_MODE)
        .inverted(Constants.MOTOR_INVERSION)
        .smartCurrentLimit(60);

    motor.configure(configuration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  public void periodic() {
    // Update simulation
    if (Robot.isSimulation()) {
      sim.periodic();
    }

    table.log("Applied Voltage", getAppliedVoltage());
    table.log("Position", getPosition());
    table.log("Velocity", getVelocity());
    table.log("Setpoint", getSetpoint());
    table.log("At Setpoint", isAtSetpoint());
  }

  /**
   * @param voltage the voltage to apply to the motor
   */
  public void setVoltage(Voltage voltage) {
    motor.setVoltage(voltage);
  }

  /**
   * @param position the position for the arm to target
   */
  public void setPosition(Angle position) {
    position =
        Rotations.of(
            Math.clamp(
                position.in(Rotations),
                Constants.MINIMUM_ANGLE.in(Rotations),
                Constants.MAXIMUM_ANGLE.in(Rotations)));

    setpoint = position;
    controller.setSetpoint(
        position.in(Rotations) * Constants.GEAR_RATIO, SparkLowLevel.ControlType.kPosition);
  }

  /**
   * @return the current position of the arm
   */
  public Angle getPosition() {
    return Rotations.of(encoder.getPosition().get() / Constants.GEAR_RATIO);
  }

  /**
   * @return the current velocity
   */
  public AngularVelocity getVelocity() {
    return RPM.of(encoder.getVelocity().get() / Constants.GEAR_RATIO);
  }

  /**
   * @return the current voltage being applied to the arm motor
   */
  public Voltage getAppliedVoltage() {
    return Volts.of(motor.getAppliedOutput().get() * motor.getBusVoltage().get());
  }

  /**
   * @param position the position to compare against
   * @return whether the arm is at that positoin
   */
  public boolean isAtPosition(Angle position) {
    return MathUtil.isNear(
        getPosition().in(Rotations),
        position.in(Rotations),
        Constants.POSITION_TOLERANCE.in(Rotations));
  }

  /**
   * @return the mechanism's position setpoint
   */
  public Angle getSetpoint() {
    return setpoint;
  }

  /**
   * @return whether the arm is at its current setpoint
   */
  public boolean isAtSetpoint() {
    return isAtPosition(getSetpoint());
  }
}
