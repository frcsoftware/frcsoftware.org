/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot.opmode;

import first.robot.Robot;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;
import org.wpilib.tunable.Tunables;

@Utility
public class PIDTuning extends PeriodicOpMode {

  public PIDTuning(Robot robot) {
    Tunables.publish("PIDTuning/HeadingPID", robot.drivetrain.getHeadingController());
    Tunables.publish("PIDTuning/DistancePID", robot.drivetrain.getDriveDistanceController());

    Tunables.publish(
        "PIDTuning/Turn-90", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(-90)));
    Tunables.publish("PIDTuning/Turn0", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(0)));
    Tunables.publish("PIDTuning/Turn90", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(90)));
    Tunables.publish(
        "PIDTuning/Turn180", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(180)));

    Tunables.publish("PIDTuning/Drive-2m", robot.drivetrain.driveDistance(-2.0));
    Tunables.publish("PIDTuning/Drive-1m", robot.drivetrain.driveDistance(-1.0));
    Tunables.publish("PIDTuning/Drive1m", robot.drivetrain.driveDistance(1.0));
    Tunables.publish("PIDTuning/Drive2m", robot.drivetrain.driveDistance(2.0));
  }
}
