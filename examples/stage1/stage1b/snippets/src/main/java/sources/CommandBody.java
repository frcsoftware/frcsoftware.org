/*
 * Copyright 2026 FRCSoftware
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package sources;

import org.wpilib.command3.Command;
import org.wpilib.drive.DifferentialDrive;

class CommandBody {
  void main() {
    // [triangleLoop]
    int number = 1;
    while (number < 4) {
      System.out.println("-".repeat(number));
      number = number + 1;
    }
    while (number > 0) {
      System.out.println("-".repeat(number));
      number = number - 1;
    }
    // [/triangleLoop]

    var exampleCommand =
        Command.noRequirements(
                coroutine -> {
                  var motor = new ExampleMotor();
                  var intake = new ExampleMotor();
                  var shoot = new ExampleMotor();

                  var differentialDrive = new DifferentialDrive(throttle -> {}, throttle -> {});

                  // [rotate90CommandBody]
                  double targetDirection = getCurrentYaw() + 90;
                  while (getCurrentYaw() < targetDirection) {
                    differentialDrive.arcadeDrive(0, 0.5);
                    coroutine.yield();
                  }
                  differentialDrive.arcadeDrive(0, 0);
                  // [/rotate90CommandBody]

                  // [fullThrottleCmdBody]
                  System.out.println("Full Speed Baby!");
                  while (true) {
                    motor.setThrottle(1.0);
                    coroutine.yield(); // Confused? We'll explain this in the section below
                  }
                  // [/fullThrottleCmdBody]

                  // PLEASE NOTE! Animation line numbers must be changed on the below snippets in
                  // the-command-body.mdx

                  // [yieldSnippet1]
                  while (true) {
                    motor.setThrottle(1.0);
                    coroutine.yield();
                  }
                  // [/yieldSnippet1]

                  // [yieldSnippet2]
                  while (true) {
                    intake.setThrottle(-.3);
                    coroutine.yield();
                  }
                  // [/yieldSnippet2]

                  // [yieldSnippet3]
                  while (true) {
                    shoot.setThrottle(.5);
                    coroutine.yield();
                  }
                  // [/yieldSnippet3]
                })
            .named("Example!");
  }

  private double getCurrentYaw() {
    return 0;
  }
}
