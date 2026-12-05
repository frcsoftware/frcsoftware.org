/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot;

import static org.wpilib.units.Units.Rotations;

import first.robot.mechanisms.*;
import first.robot.simulation.CoralSim;
import first.robot.simulation.RobotVisualization;
import org.wpilib.command3.Scheduler;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.telemetry.Telemetry;

public class Robot extends OpModeRobot {

  public final Drive drive = new Drive();
  // [CreateSuperstructure]
  public final Superstructure superstructure = new Superstructure();
  // [/CreateSuperstructure]
  public final Claw claw = new Claw();
  public final Intake intake = new Intake();
  public final Indexer indexer = new Indexer();
  public final RobotVisualization robotVisualization =
      new RobotVisualization(
          superstructure::getElevatorPosition, Rotations::zero, intake::getPivotPosition);

  public final CoralSim coralSim =
      new CoralSim(
          drive::getPose,
          superstructure::getElevatorPosition,
          superstructure::getArmPosition,
          claw::getAppliedVoltage,
          intake::getPivotPosition,
          intake::getRollersAppliedVoltage,
          indexer::getAppliedVoltage);

  @Override
  public void robotPeriodic() {
    drive.periodic();
    // [SuperstructurePeriodic]
    superstructure.periodic();
    // [/SuperstructurePeriodic]
    claw.periodic();
    intake.periodic();
    indexer.periodic();

    robotVisualization.periodic();

    Scheduler.getDefault().run();

    Telemetry.log("Scheduler", Scheduler.getDefault());

    if (isSimulation()) {
      coralSim.periodic();
    }
  }
}
