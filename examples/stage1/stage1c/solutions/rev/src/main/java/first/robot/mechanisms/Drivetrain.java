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
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.simulation.DrivetrainSim;
import java.util.function.DoubleSupplier;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.drive.DifferentialDrive;
import org.wpilib.framework.RobotBase;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.hardware.imu.OnboardIMU;
import org.wpilib.hardware.imu.OnboardIMU.MountOrientation;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;

// [checkin]
public class Drivetrain implements Mechanism {
  private final SparkMax leftLeader = new SparkMax(CANPort.CAN_S0, 0, MotorType.kBrushless);
  private final SparkMax leftFollower = new SparkMax(CANPort.CAN_S0, 1, MotorType.kBrushless);
  private final SparkMax rightLeader = new SparkMax(CANPort.CAN_S0, 2, MotorType.kBrushless);
  private final SparkMax rightFollower = new SparkMax(CANPort.CAN_S0, 3, MotorType.kBrushless);

  private final DifferentialDrive differentialDrive =
      new DifferentialDrive(leftLeader::setThrottle, rightLeader::setThrottle);

  // [IMU]
  private final OnboardIMU imu = new OnboardIMU(MountOrientation.FLAT);
  // [/IMU]
  private final DrivetrainSim drivetrainSim = new DrivetrainSim(leftLeader, rightLeader);

  // [wheel]
  private static final double WHEEL_RADIUS = UnitConversions.inchesToMeters(3.0);
  // [/wheel]

  // [gearRatio]
  private static final double GEAR_RATIO = 10.71;
  // [/gearRatio]

  private final PIDController driveDistanceController = new PIDController(4, 0, 0.5);
  private final PIDController headingController = new PIDController(1.5, 0, 0.1);

  // [sensors]
  private final RelativeEncoder leftEncoder = leftLeader.getEncoder();
  private final RelativeEncoder rightEncoder = rightLeader.getEncoder();
  // [/sensors]
  // [/checkin]
  // [telemetryTable]
  private final TelemetryTable table = Telemetry.getTable("Drive");
  // [/telemetryTable]
  // [turnTable]
  private final TelemetryTable turnTable = table.getTable("Turn in Place");
  // [/turnTable]
  // [driveDistTable]
  private final TelemetryTable driveDistanceTable = table.getTable("Drive Distance");

  // [/driveDistTable]
  // [checkinHalf]
  public Drivetrain() {
    var leftConfig = new SparkMaxConfig().inverted(true);
    leftLeader.configure(
        leftConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    leftFollower.configure(
        leftConfig.follow(leftLeader),
        ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);

    var rightConfig = new SparkMaxConfig().inverted(false);
    rightLeader.configure(
        rightConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    rightFollower.configure(
        rightConfig.follow(rightLeader),
        ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);

    setDefaultCommand(idle());

    // [pidController2]
    driveDistanceController.setTolerance(0.05, 0.05);
    headingController.setTolerance(0.05, 0.2);
    headingController.enableContinuousInput(-Math.PI, Math.PI);
    // [/pidController2]
  }

  // [/checkinHalf]
  public Command idle() {
    return run(coroutine -> {
          while (true) {
            differentialDrive.arcadeDrive(0.0, 0.0);
            coroutine.yield();
          }
        })
        .named("Idle");
  }

  public Command arcadeDrive(DoubleSupplier forwardThrottle, DoubleSupplier rotationThrottle) {
    return run(coroutine -> {
          while (true) {
            differentialDrive.arcadeDrive(
                forwardThrottle.getAsDouble(), -rotationThrottle.getAsDouble());
            coroutine.yield();
          }
        })
        .named("Drive");
  }

  // [checkinTurnInPlaceFull]
  // [checkinTurnInPlace1]
  public Command turnInPlace(Rotation2d target) {
    return run(coroutine -> {
          // [headingController]
          headingController.setSetpoint(target.getRadians());
          headingController.reset();
          // [/headingController]

          while (!headingController.atSetpoint()) {
            // [calculate]
            double effort = headingController.calculate(getHeading().getRadians());

            differentialDrive.arcadeDrive(0, effort);
            // [/calculate]

            // [/checkinTurnInPlace1]
            // [turnTableLogs]
            turnTable.log("Target", target);
            turnTable.log("Current", getHeading());
            turnTable.log("Error", Radians.of(headingController.getError()));
            turnTable.log("Effort", effort);
            // [/turnTableLogs]

            // [checkinTurnInPlace2]
            coroutine.yield();
          }
        })
        .named("Turn in Place to angle " + target.getDegrees() + "deg");
  }

  // [/checkinTurnInPlace2]
  // [/checkinTurnInPlaceFull]

  // [checkupDriveDistanceFull]
  // [checkupDriveDistance1]
  public Command driveDistance(double distanceMeters) {
    return run(coroutine -> {
          // [startingDistDrive]
          double startingDistance = (getLeftDistance() + getRightDistance()) / 2;
          double targetDistance = startingDistance + distanceMeters;
          // [/startingDistDrive]

          // [setPointResetDisDrive]
          driveDistanceController.setSetpoint(targetDistance);
          driveDistanceController.reset();
          // [/setPointResetDisDrive]

          while (!driveDistanceController.atSetpoint()) {
            // [currentDis]
            double currentDistance = (getLeftDistance() + getRightDistance()) / 2;
            // [/currentDis]

            // [effort]
            double effort = driveDistanceController.calculate(currentDistance);
            differentialDrive.arcadeDrive(effort, 0);
            // [/effort]
            // [/checkupDriveDistance1]

            // [driveDistTableAll]
            driveDistanceTable.log("Target", Meters.of(targetDistance));
            driveDistanceTable.log("Current", Meters.of(currentDistance));
            driveDistanceTable.log("Error", Meters.of(driveDistanceController.getError()));
            driveDistanceTable.log("Effort", effort);
            // [/driveDistTableAll]
            // [checkupDriveDistance2]
            coroutine.yield();
          }
        })
        .named("Drive Distance " + distanceMeters + "m");
  }

  // [/checkupDriveDistance2]
  // [/checkupDriveDistanceFull]

  public PIDController getHeadingController() {
    return headingController;
  }

  public PIDController getDriveDistanceController() {
    return driveDistanceController;
  }

  // [periodic]
  public void periodic() {
    if (RobotBase.isSimulation()) {
      drivetrainSim.periodic();
    }

    // [telemetryLog]
    table.log("Left Distance", Meters.of(getLeftDistance()));
    table.log("Left Velocity", MetersPerSecond.of(getLeftVelocity()));
    table.log("Right Distance", Meters.of(getRightDistance()));
    table.log("Right Velocity", MetersPerSecond.of(getRightVelocity()));
    table.log("Heading", getHeading());
    table.log("Active Commands", getRunningCommands().stream().map(Command::name).toArray());
    // [/telemetryLog]
  }

  // [/periodic]

  // [checkinEncoders]
  // [getDistance]
  // [getLeftDistance]
  public double getLeftDistance() {
    return UnitConversions.rotationsToRadians(leftEncoder.getPosition().get())
        / GEAR_RATIO
        * WHEEL_RADIUS;
  }

  // [/getLeftDistance]

  public double getRightDistance() {
    return UnitConversions.rotationsToRadians(rightEncoder.getPosition().get())
        / GEAR_RATIO
        * WHEEL_RADIUS;
  }

  // [/getDistance]

  // [getVelocity]
  // [getLeftVelocity]
  public double getLeftVelocity() {
    return UnitConversions.rotationsPerMinuteToRadiansPerSecond(leftEncoder.getVelocity().get())
        / GEAR_RATIO
        * WHEEL_RADIUS;
  }

  // [/getLeftVelocity]
  public double getRightVelocity() {
    return UnitConversions.rotationsPerMinuteToRadiansPerSecond(rightEncoder.getVelocity().get())
        / GEAR_RATIO
        * WHEEL_RADIUS;
  }

  // [/getVelocity]

  // [getHeading]
  public Rotation2d getHeading() {
    return imu.getRotation2d();
  }

  // [/getHeading]
  // [setPose]
  public void setPose(Pose2d pose) {
    drivetrainSim.setPose(pose);
  }
  // [/setPose]
}
  // [/checkinEncoders]
