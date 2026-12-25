/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.mechanisms;

import static org.wpilib.units.Units.*;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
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
    static final CANBus BUS = new CANBus(CANPort.CAN_S1);

    static final NeutralModeValue NEUTRAL_MODE = NeutralModeValue.Brake;

    static final InvertedValue LEADER_INVERSION = InvertedValue.Clockwise_Positive;
    static final MotorAlignmentValue FOLLOWER_ALIGNMENT = MotorAlignmentValue.Opposed;

    static final double CURRENT_LIMIT = 60;

    static final double GEAR_RATIO =
        (44.0 / 14.0) * (42.0 / 22.0); // Two stage, 14:44, 22:44 reductions
    static final Distance PULLEY_CIRCUMFERENCE =
        Meters.of(24 * 0.005); // Convert 24t pulley to circumference, in m

    static final Distance MINIMUM_HEIGHT = Meters.zero();
    static final Distance MAXIMUM_HEIGHT = Meters.of(1.347);

    static final double kS = 0;
    static final double kG = 0.294;
    static final double kV = 0.118;
    static final double kA = 0.001;
    static final double kP = 25;
    static final double kI = 0;
    static final double kD = 3.2;

    static final Distance POSITION_TOLERANCE = Meters.of(0.5);
  }

  private final TalonFX leader = new TalonFX(Constants.LEADER_ID, Constants.BUS);
  private final TalonFX follower = new TalonFX(Constants.FOLLOWER_ID, Constants.BUS);

  private final ElevatorSim sim = new ElevatorSim(leader, follower);

  // [VoltageOut]
  private final VoltageOut voltageRequest = new VoltageOut(0);
  // [/VoltageOut]
  // [PositionVoltage]
  private final PositionVoltage positionRequest = new PositionVoltage(0);
  // [/PositionVoltage]

  // [StatusSignals]
  private final StatusSignal<Voltage> appliedVoltageSignal = leader.getMotorVoltage();
  private final StatusSignal<Angle> positionSignal = leader.getPosition();
  private final StatusSignal<AngularVelocity> velocitySignal = leader.getVelocity();
  private final StatusSignal<Current> leaderStatorCurrentSignal = leader.getStatorCurrent();
  private final StatusSignal<Current> followerStatorCurrentSignal = follower.getStatorCurrent();
  private final StatusSignal<Current> leaderSupplyCurrentSignal = leader.getSupplyCurrent();
  private final StatusSignal<Current> followerSupplyCurrentSignal = follower.getSupplyCurrent();
  // [/StatusSignals]

  // [TelemetryTable]
  private final TelemetryTable table = Telemetry.getTable("Elevator");

  // [/TelemetryTable]

  public Elevator() {
    TalonFXConfiguration configuration = new TalonFXConfiguration();
    // [MotorOutputConfig]
    configuration.MotorOutput.withNeutralMode(Constants.NEUTRAL_MODE)
        .withInverted(Constants.LEADER_INVERSION);
    // [/MotorOutputConfig]
    configuration.Feedback.withSensorToMechanismRatio(Constants.GEAR_RATIO);
    configuration.Slot0.withKS(Constants.kS)
        .withKG(Constants.kG)
        .withKV(Constants.kV)
        .withKA(Constants.kA)
        .withKP(Constants.kP)
        .withKI(Constants.kI)
        .withKD(Constants.kD)
        .withGravityType(GravityTypeValue.Elevator_Static);

    // [CurrentLimitConfig]
    configuration.CurrentLimits.withStatorCurrentLimit(Constants.CURRENT_LIMIT)
        .withStatorCurrentLimitEnable(true)
        .withSupplyCurrentLimit(Constants.CURRENT_LIMIT)
        .withSupplyCurrentLimitEnable(true);
    // [/CurrentLimitConfig]

    // [ApplyConfigs]
    leader.getConfigurator().apply(configuration);
    follower.getConfigurator().apply(configuration);
    // [/ApplyConfigs]

    // [SetFollow]
    follower.setControl(new Follower(leader.getDeviceID(), Constants.FOLLOWER_ALIGNMENT));
    // [/SetFollow]
  }

  public void periodic() {
    // Update simulation
    if (Robot.isSimulation()) {
      sim.periodic();
    }

    // [StatusSignalsUpdate]
    BaseStatusSignal.refreshAll(
        appliedVoltageSignal,
        positionSignal,
        velocitySignal,
        leaderStatorCurrentSignal,
        followerStatorCurrentSignal,
        leaderSupplyCurrentSignal,
        followerSupplyCurrentSignal);
    // [/StatusSignalsUpdate]

    // [Telemetry]
    table.log("Applied Voltage", getAppliedVoltage());
    table.log("Position", getPosition());
    table.log("Velocity", getVelocity());
    table.log("At Setpoint", isAtSetpoint());
    table.log("Setpoint", getSetpoint());
    table.log("Leader Stator Current", leaderStatorCurrentSignal.getValue());
    table.log("Leader Supply Current", leaderSupplyCurrentSignal.getValue());
    table.log("Follower Stator Current", followerStatorCurrentSignal.getValue());
    table.log("Follower Supply Current", followerSupplyCurrentSignal.getValue());
    // [/Telemetry]
  }

  /**
   * @param voltage the voltage to apply to the motors
   */
  // [SetVoltage]
  public void setVoltage(Voltage voltage) {
    leader.setControl(voltageRequest.withOutput(voltage));
  }

  // [/SetVoltage]

  /**
   * @param position the position for the elevator to target, in meters
   */
  // [SetPosition]
  public void setPosition(Distance position) {
    position =
        Meters.of(
            Math.clamp(
                position.in(Meters),
                Constants.MINIMUM_HEIGHT.in(Meters),
                Constants.MAXIMUM_HEIGHT.in(Meters)));

    leader.setControl(
        positionRequest.withPosition(position.div(Constants.PULLEY_CIRCUMFERENCE).in(Value)));
  }

  // [/SetPosition]

  /**
   * @return the position of the elevator, in meters
   */
  // [GetPosition]
  public Distance getPosition() {
    return positionSignal.getValue().per(Rotations).times(Constants.PULLEY_CIRCUMFERENCE);
  }

  // [/GetPosition]

  /**
   * @return the velocity of the elevator, in meters per second
   */
  // [GetVelocity]
  public LinearVelocity getVelocity() {
    return MetersPerSecond.of(
        velocitySignal.getValue().in(RotationsPerSecond)
            * Constants.PULLEY_CIRCUMFERENCE.in(Meters));
  }

  // [/GetVelocity]

  /**
   * @return the current voltage being applied to the arm motor
   */
  public Voltage getAppliedVoltage() {
    return appliedVoltageSignal.getValue();
  }

  // [GetSetpoint]
  public Distance getSetpoint() {
    return positionRequest
        .getPositionMeasure()
        .per(Rotations)
        .times(Constants.PULLEY_CIRCUMFERENCE);
  }

  // [/GetSetpoint]

  /**
   * @param position the position to compare against, in meters
   * @return whether the elevator is at that position
   */
  // [IsAtPosition]
  public boolean isAtPosition(Distance position) {
    return MathUtil.isNear(
        getPosition().in(Meters), position.in(Meters), Constants.POSITION_TOLERANCE.in(Meters));
  }

  // [/IsAtPosition]

  /**
   * @return whether the elevator is at its current setpoint
   */
  // [IsAtSetpoint]
  public boolean isAtSetpoint() {
    return isAtPosition(getSetpoint());
  }
  // [/IsAtSetpoint]
}
