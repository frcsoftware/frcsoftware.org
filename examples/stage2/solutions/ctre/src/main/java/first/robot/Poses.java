/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot;

import java.util.List;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Transform2d;
import org.wpilib.math.geometry.Translation2d;

public class Poses {

  // [BlueReefA]
  public static final Pose2d BLUE_REEF_A =
      new Pose2d(
          FieldConstants.BLUE_REEF_CENTER.plus(new Translation2d(1.43, -0.164309)),
          Rotation2d.ZERO);
  // [/BlueReefA]
  // [BlueReefB]
  public static final Pose2d BLUE_REEF_B = FieldConstants.mirrorX(BLUE_REEF_A);
  // [/BlueReefB]
  // [RemainingBlue]
  public static final Pose2d BLUE_REEF_C =
      BLUE_REEF_A.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(60));
  public static final Pose2d BLUE_REEF_D =
      BLUE_REEF_B.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(60));
  public static final Pose2d BLUE_REEF_E =
      BLUE_REEF_A.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(120));
  public static final Pose2d BLUE_REEF_F =
      BLUE_REEF_B.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(120));
  public static final Pose2d BLUE_REEF_G =
      BLUE_REEF_A.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(180));
  public static final Pose2d BLUE_REEF_H =
      BLUE_REEF_B.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(180));
  public static final Pose2d BLUE_REEF_I =
      BLUE_REEF_A.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(240));
  public static final Pose2d BLUE_REEF_J =
      BLUE_REEF_B.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(240));
  public static final Pose2d BLUE_REEF_K =
      BLUE_REEF_A.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(300));
  public static final Pose2d BLUE_REEF_L =
      BLUE_REEF_B.rotateAround(FieldConstants.BLUE_REEF_CENTER, Rotation2d.fromDegrees(300));
  // [/RemainingBlue]

  // [Lists]
  public static final List<Pose2d> BLUE_REEF_LEFT_POSES =
      List.of(BLUE_REEF_A, BLUE_REEF_C, BLUE_REEF_E, BLUE_REEF_G, BLUE_REEF_I, BLUE_REEF_K);
  public static final List<Pose2d> BLUE_REEF_RIGHT_POSES =
      List.of(BLUE_REEF_B, BLUE_REEF_D, BLUE_REEF_F, BLUE_REEF_H, BLUE_REEF_J, BLUE_REEF_L);
  // [/Lists]

  // [Prealign]
  public static final Transform2d REEF_PREALIGN_TRANSFORM =
      new Transform2d(0.3, 0, Rotation2d.ZERO);
  // [/Prealign]
}
