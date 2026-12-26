/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import com.ctre.phoenix6.hardware.TalonFX;
import com.revrobotics.spark.SparkMax;
import org.wpilib.math.geometry.Pose2d;

public class DrivetrainSim {
  public DrivetrainSim(TalonFX leftLeader, TalonFX rightLeader) {}

  public DrivetrainSim(SparkMax leftLeader, SparkMax rightLeader) {}

  public void periodic() {}

  public void setPose(Pose2d pose) {}
}
