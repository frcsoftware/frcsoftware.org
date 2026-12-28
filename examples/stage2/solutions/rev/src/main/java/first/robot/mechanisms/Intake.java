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
import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.util.MathUtil;
import org.wpilib.math.util.Units;
import org.wpilib.simulation.FlywheelSim;
import org.wpilib.simulation.SingleJointedArmSim;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.*;

public class Intake implements Mechanism {
  private static class Constants {
    static final int PIVOT_ID = 30;
    static final int ROLLERS_ID = 31;

    static final CANPort BUS = CANPort.CAN_S1;

    static final boolean PIVOT_INVERSION = true;

    static final double PIVOT_RATIO =
        (60.0 / 16.0)
            * (70.0 / 18.0)
            * (42.0 / 10.0); // Three stage, 60:16, 70:18, 42:10 reductions

    // The SPARK's PID output is a duty cycle [-1, 1] and its error is in motor rotations,
    // so PID gains in volts per pivot rotation are divided by this voltage and the gear ratio
    static final double NOMINAL_VOLTAGE = 12;

    // Gains in volts and pivot rotations
    static final double PIVOT_kP = 100;
    static final double PIVOT_kI = 0;
    static final double PIVOT_kD = 3;

    static final Angle PIVOT_POSITION_TOLERANCE = Degrees.of(5);

    static final Distance PIVOT_ARM_LENGTH = Inches.of(5.2692);
    static final Mass PIVOT_ARM_MASS = Pounds.of(12.296);
    static final Angle PIVOT_ARM_MIN_ANGLE = Degrees.of(-3.206);
    static final Angle PIVOT_ARM_MAX_ANGLE = Degrees.of(138.469);

    static final boolean ROLLERS_INVERSION = true;

    static final double ROLLERS_RATIO = (42.0 / 12.0); // Single stage, 42:12 reduction

    static final double ROLLERS_J = 0.0002;

    static final double SIM_BUS_VOLTAGE = 12;
  }

  private final SparkMax pivot =
      new SparkMax(Constants.BUS, Constants.PIVOT_ID, SparkLowLevel.MotorType.kBrushless);
  private final SparkMax rollers =
      new SparkMax(Constants.BUS, Constants.ROLLERS_ID, SparkLowLevel.MotorType.kBrushless);

  private final RelativeEncoder pivotEncoder = pivot.getEncoder();
  private final RelativeEncoder rollersEncoder = rollers.getEncoder();
  private final SparkClosedLoopController pivotController = pivot.getClosedLoopController();

  private Angle pivotSetpoint = Rotations.of(0);

  // Sim stuff
  private final SparkMaxSim pivotSimState = new SparkMaxSim(pivot, DCMotor.getNEO(1));
  private final SparkMaxSim rollersSimState = new SparkMaxSim(rollers, DCMotor.getNEO(1));

  private final SingleJointedArmSim pivotSim =
      new SingleJointedArmSim(
          DCMotor.getNEO(1),
          Constants.PIVOT_RATIO,
          SingleJointedArmSim.estimateMOI(
              Constants.PIVOT_ARM_LENGTH.in(Meters), Constants.PIVOT_ARM_MASS.in(Kilogram)),
          Constants.PIVOT_ARM_LENGTH.in(Meters),
          Constants.PIVOT_ARM_MIN_ANGLE.in(Radians),
          Constants.PIVOT_ARM_MAX_ANGLE.in(Radians),
          true,
          Constants.PIVOT_ARM_MAX_ANGLE.in(Radians));
  private final FlywheelSim rollersSim =
      new FlywheelSim(
          Models.flywheelFromPhysicalConstants(
              DCMotor.getNEO(1), Constants.ROLLERS_J, Constants.ROLLERS_RATIO),
          DCMotor.getNEO(1));

  private final TelemetryTable table = Telemetry.getTable("Intake");
  private final TelemetryTable pivotTable = table.getTable("Pivot");
  private final TelemetryTable rollersTable = table.getTable("Rollers");

  public Intake() {
    double pidScale = 1 / (Constants.NOMINAL_VOLTAGE * Constants.PIVOT_RATIO);

    SparkMaxConfig pivotConfiguration = new SparkMaxConfig();
    pivotConfiguration
        .idleMode(SparkBaseConfig.IdleMode.kBrake)
        .inverted(Constants.PIVOT_INVERSION)
        .smartCurrentLimit(60);
    pivotConfiguration
        .closedLoop
        .p(Constants.PIVOT_kP * pidScale)
        .i(Constants.PIVOT_kI * pidScale)
        .d(Constants.PIVOT_kD * pidScale);

    pivot.configure(
        pivotConfiguration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    SparkMaxConfig rollersConfiguration = new SparkMaxConfig();
    rollersConfiguration
        .idleMode(SparkBaseConfig.IdleMode.kBrake)
        .inverted(Constants.ROLLERS_INVERSION)
        .smartCurrentLimit(60);

    rollers.configure(
        rollersConfiguration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    // Setup sim

    pivotSimState.setPosition(getPivotSimMotorPosition());
  }

  public void periodic() {
    // Update simulation
    if (Robot.isSimulation()) {
      simPeriodic();
    }

    pivotTable.log("Applied Voltage", getPivotAppliedVoltage());
    pivotTable.log("Output Current", Amps.of(pivot.getOutputCurrent().get()));
    pivotTable.log("Target Position", pivotSetpoint);
    pivotTable.log("Position", getPivotPosition());
    pivotTable.log("Velocity", getPivotVelocity());
    pivotTable.log("At Setpoint", isPivotAtSetpoint());
    pivotTable.log("Error", pivotSetpoint.minus(getPivotPosition()).in(Rotations));

    rollersTable.log("Applied Voltage", getRollersAppliedVoltage());
    rollersTable.log("Output Current", Amps.of(rollers.getOutputCurrent().get()));
    rollersTable.log("Velocity", getRollersVelocity());

    table.log("Active Commands", getRunningCommands().toString());
  }

  public void simPeriodic() {
    pivotSim.setInputVoltage(
        Math.clamp(pivotSimState.getAppliedOutput() * Constants.SIM_BUS_VOLTAGE, -12, 12));
    pivotSim.update(0.02);

    double pivotMotorVelocity =
        Units.radiansToRotations(pivotSim.getVelocity()) * Constants.PIVOT_RATIO * 60; // RPM
    pivotSimState.iterate(pivotMotorVelocity, Constants.SIM_BUS_VOLTAGE, 0.02);
    pivotSimState.setPosition(getPivotSimMotorPosition());

    rollersSim.setInputVoltage(rollersSimState.getAppliedOutput() * Constants.SIM_BUS_VOLTAGE);
    rollersSim.update(0.02);

    double rollersMotorVelocity =
        Units.radiansToRotations(rollersSim.getAngularVelocity())
            * Constants.ROLLERS_RATIO
            * 60; // RPM
    rollersSimState.iterate(rollersMotorVelocity, Constants.SIM_BUS_VOLTAGE, 0.02);
  }

  /**
   * @return the simulated pivot angle, in motor rotations
   */
  private double getPivotSimMotorPosition() {
    return Units.radiansToRotations(pivotSim.getAngle()) * Constants.PIVOT_RATIO;
  }

  public Command setState(Voltage rollerVoltage, Angle pivotPosition) {
    Angle pivotTarget =
        Rotations.of(
            Math.clamp(
                pivotPosition.in(Rotations),
                Constants.PIVOT_ARM_MIN_ANGLE.in(Rotations),
                Constants.PIVOT_ARM_MAX_ANGLE.in(Rotations)));
    return run(coroutine -> {
          rollers.setVoltage(rollerVoltage);
          pivotSetpoint = pivotTarget;
          pivotController.setSetpoint(
              pivotTarget.in(Rotations) * Constants.PIVOT_RATIO,
              SparkLowLevel.ControlType.kPosition);
          coroutine.park();
        })
        .named("Set Intake State");
  }

  public Command setState(State state) {
    return setState(state.rollerVoltage, state.pivotPosition);
  }

  /**
   * @return the current position of the pivot, in rotations
   */
  public Angle getPivotPosition() {
    return Rotations.of(pivotEncoder.getPosition().get() / Constants.PIVOT_RATIO);
  }

  /**
   * @return the current velocity of the pivot
   */
  public AngularVelocity getPivotVelocity() {
    return RPM.of(pivotEncoder.getVelocity().get() / Constants.PIVOT_RATIO);
  }

  /**
   * @return the current voltage being applied to the pivot motor
   */
  public Voltage getPivotAppliedVoltage() {
    return Volts.of(pivot.getAppliedOutput().get() * pivot.getBusVoltage().get());
  }

  /**
   * @return the current velocity of the rollers motor
   */
  public AngularVelocity getRollersVelocity() {
    return RPM.of(rollersEncoder.getVelocity().get());
  }

  /**
   * @return the current voltage being applied to the rollers motor
   */
  public Voltage getRollersAppliedVoltage() {
    return Volts.of(rollers.getAppliedOutput().get() * rollers.getBusVoltage().get());
  }

  /**
   * @param position the position to compare against, in rotations
   * @return whether the arm is at that positoin
   */
  public boolean isPivotAtPosition(Angle position) {
    return MathUtil.isNear(
        getPivotPosition().in(Rotations),
        position.in(Rotations),
        Constants.PIVOT_POSITION_TOLERANCE.in(Rotations));
  }

  /**
   * @return whether the arm is at its current setpoint
   */
  public boolean isPivotAtSetpoint() {
    return isPivotAtPosition(pivotSetpoint);
  }

  public enum State {
    RETRACTED(Volts.of(0), Constants.PIVOT_ARM_MAX_ANGLE),
    INTAKING(Volts.of(12), Constants.PIVOT_ARM_MIN_ANGLE),
    OUTTAKING(Volts.of(-12), Constants.PIVOT_ARM_MIN_ANGLE);

    private final Voltage rollerVoltage;
    private final Angle pivotPosition;

    State(Voltage rollerVoltage, Angle pivotPosition) {
      this.rollerVoltage = rollerVoltage;
      this.pivotPosition = pivotPosition;
    }
  }
}
