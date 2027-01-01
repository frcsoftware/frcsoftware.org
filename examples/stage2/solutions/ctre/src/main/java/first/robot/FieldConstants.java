/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package first.robot;

import java.util.List;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;
import org.wpilib.fields.Fields;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;

public class FieldConstants {

  public static final double fieldWidth = Fields.FRC_2025_REEFSCAPE_WELDED.width;
  public static final double fieldLength = Fields.FRC_2025_REEFSCAPE_WELDED.length;

  // [ReefCenters]
  public static final Translation2d BLUE_REEF_CENTER = new Translation2d(4.284788, 0);
  public static final Translation2d RED_REEF_CENTER = mirrorX(BLUE_REEF_CENTER);
  // [/ReefCenters]

  // [TranslationMirrorX]
  public static Translation2d mirrorX(Translation2d translation) {
    return new Translation2d(translation.getX(), -translation.getY());
  }
  // [/TranslationMirrorX]

  // [PoseMirrorX]
  public static Pose2d mirrorX(Pose2d pose) {
    return new Pose2d(mirrorX(pose.getTranslation()), pose.getRotation().unaryMinus());
  }
  // [/PoseMirrorX]

  // [TranslationMirrorY]
  public static Translation2d mirrorY(Translation2d translation) {
    return new Translation2d(-translation.getX(), translation.getY());
  }
  // [/TranslationMirrorY]

  // [PoseMirrorY]
  public static Pose2d mirrorY(Pose2d pose) {
    return new Pose2d(mirrorY(pose.getTranslation()), Rotation2d.PI.minus(pose.getRotation()));
  }
  // [/PoseMirrorY]

  // [TranslationRotate]
  public static Translation2d rotateAboutCenter(Translation2d translation) {
    return mirrorX(mirrorY(translation));
  }
  // [/TranslationRotate]

  // [PoseRotate]
  public static Pose2d rotateAboutCenter(Pose2d pose) {
    return mirrorX(mirrorY(pose));
  }
  // [/PoseRotate]

  // [ShouldFlip]
  public static boolean shouldFlip() {
    return MatchState.getAlliance().isPresent() && MatchState.getAlliance().get() == Alliance.RED;
  }
  // [/ShouldFlip]

  // [TranslationFlip]
  public static Translation2d handleFlip(Translation2d translation) {
    return shouldFlip() ? rotateAboutCenter(translation) : translation;
  }
  // [/TranslationFlip]

  // [PoseFlip]
  public static Pose2d handleFlip(Pose2d pose) {
    return shouldFlip() ? rotateAboutCenter(pose) : pose;
  }
  // [/PoseFlip]

  // [PoseFlipList]
  public static List<Pose2d> handleFlip(List<Pose2d> poses) {
    return poses.stream().map(FieldConstants::handleFlip).toList();
  }
  // [/PoseFlipList]
}
