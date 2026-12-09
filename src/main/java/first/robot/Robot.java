// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package first.robot;

import com.ctre.phoenix6.CANBus;
import first.robot.mechanisms.Elevator;
import org.jspecify.annotations.NullMarked;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.epilogue.Epilogue;
import org.wpilib.epilogue.Logged;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.hardware.bus.CANPort;

/// Robot
@NullMarked
@Logged
public class Robot extends OpModeRobot {
  public final Elevator elevator = new Elevator(1, new CANBus(CANPort.CAN_D0));
  public final CommandXboxController c_pilot = new CommandXboxController(0);

  public Robot() {
  }

  @Override
  public void robotPeriodic() {
    Scheduler.getDefault().run();
    Epilogue.update(this);
  }
}
