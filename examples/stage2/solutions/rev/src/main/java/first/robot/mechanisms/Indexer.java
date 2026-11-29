/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.mechanisms;

import static org.wpilib.units.Units.*;

import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import first.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.hardware.discrete.DigitalInput;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.util.Units;
import org.wpilib.simulation.FlywheelSim;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Voltage;

public class Indexer implements Mechanism {
  private static class Constants {
    static final int MOTOR_ID = 35;
    static final CANPort BUS = CANPort.CAN_S1;

    static final double GEAR_RATIO = (48.0 / 12.0); // One stage, 48:12 reduction

    static final double J = 0.00001;

    static final double SIM_BUS_VOLTAGE = 12;
  }

  private final SparkMax motor =
      new SparkMax(Constants.BUS, Constants.MOTOR_ID, SparkLowLevel.MotorType.kBrushless);
  private final DigitalInput sensor = new DigitalInput(0);

  private final SparkMaxSim simState = new SparkMaxSim(motor, DCMotor.getNEO(1));

  private final FlywheelSim sim =
      new FlywheelSim(
          Models.flywheelFromPhysicalConstants(
              DCMotor.getNEO(1), Constants.J, Constants.GEAR_RATIO),
          DCMotor.getNEO(1));

  private final TelemetryTable table = Telemetry.getTable("Indexer");

  public void periodic() {
    // Update simulation
    if (Robot.isSimulation()) {
      simPeriodic();
    }

    table.log("Applied Voltage", getAppliedVoltage());
    table.log("Output Current", getOutputCurrent());
    table.log("Active Commands", getRunningCommands().toString());

    table.log("Has Coral", sensor.get());
  }

  public void simPeriodic() {
    sim.setInputVoltage(simState.getAppliedOutput() * Constants.SIM_BUS_VOLTAGE);
    sim.update(0.02);

    double motorVelocity =
        Units.radiansToRotations(sim.getAngularVelocity()) * Constants.GEAR_RATIO * 60; // RPM
    simState.iterate(motorVelocity, Constants.SIM_BUS_VOLTAGE, 0.02);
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
    INTAKE(Volts.of(12)),
    HOLD(Volts.of(3)),
    ;

    private final Voltage voltage;

    Voltages(Voltage voltage) {
      this.voltage = voltage;
    }
  }
}
