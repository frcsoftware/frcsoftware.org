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
import org.wpilib.tunable.TunableTable;
import org.wpilib.tunable.Tunables;

@Utility
public class PIDTuning extends PeriodicOpMode {

  public PIDTuning(Robot robot) {
    TunableTable table = Tunables.getTable("PIDTuning");

    table.publish("HeadingPID", robot.drivetrain.getHeadingController());
    table.publish("DistancePID", robot.drivetrain.getDriveDistanceController());

    table.publish("Turn-90", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(-90)));
    table.publish("Turn0", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(0)));
    table.publish("Turn90", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(90)));
    table.publish("Turn180", robot.drivetrain.turnInPlace(Rotation2d.fromDegrees(180)));

    table.publish("Drive-2m", robot.drivetrain.driveDistance(-2.0));
    table.publish("Drive-1m", robot.drivetrain.driveDistance(-1.0));
    table.publish("Drive1m", robot.drivetrain.driveDistance(1.0));
    table.publish("Drive2m", robot.drivetrain.driveDistance(2.0));
  }
}
