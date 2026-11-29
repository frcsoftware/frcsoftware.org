/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.mechanisms;

import static org.wpilib.units.Units.*;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.Robot;
import first.robot.simulation.ClawSim;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.hardware.discrete.DigitalInput;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Voltage;

public class Claw implements Mechanism {
  private static class Constants {
    static final int MOTOR_ID = 23;
    static final CANPort BUS = CANPort.CAN_S2;

    static final boolean MOTOR_INVERSION = true;

    static final SparkBaseConfig.IdleMode NEUTRAL_MODE = SparkBaseConfig.IdleMode.kBrake;

    static final int SENSOR_ID = 1;
  }

  private final SparkMax motor =
      new SparkMax(Constants.BUS, Constants.MOTOR_ID, SparkLowLevel.MotorType.kBrushless);
  private final DigitalInput sensor = new DigitalInput(Constants.SENSOR_ID);

  private final ClawSim sim = new ClawSim(motor);

  private final TelemetryTable table = Telemetry.getTable("Claw");

  public Claw() {
    SparkMaxConfig configuration = new SparkMaxConfig();
    configuration.inverted(Constants.MOTOR_INVERSION).idleMode(Constants.NEUTRAL_MODE);
    motor.configure(configuration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  public void periodic() {
    // Update simulation
    if (Robot.isSimulation()) {
      sim.periodic();
    }

    table.log("Applied Voltage", getAppliedVoltage());
    table.log("Output Current", getOutputCurrent());
    table.log("Active Commands", getRunningCommands().toString());

    table.log("Has Coral", hasCoral());
  }

  /**
   * @param voltage the voltage to apply to the motor
   * @return a command
   */
  public Command setVoltage(Voltage voltage) {
    return run((coroutine) -> {
          motor.setVoltage(voltage);
          coroutine.park();
        })
        .named("Set Voltage: " + voltage.in(Volts) + "V");
  }

  /**
   * @param voltage the voltage to apply to the motor
   * @return a command
   */
  public Command setVoltage(Voltages voltage) {
    return setVoltage(voltage.voltage);
  }

  public boolean hasCoral() {
    return sensor.get();
  }

  public Voltage getAppliedVoltage() {
    return Volts.of(motor.getAppliedOutput().get() * motor.getBusVoltage().get());
  }

  public Current getOutputCurrent() {
    return Amps.of(motor.getOutputCurrent().get());
  }

  public enum Voltages {
    OFF(Volts.of(0)),
    HOLD_CORAL(Volts.of(6)),
    SCORE_CORAL(Volts.of(-6)),
    ;
    private final Voltage voltage;

    Voltages(Voltage voltage) {
      this.voltage = voltage;
    }
  }
}
