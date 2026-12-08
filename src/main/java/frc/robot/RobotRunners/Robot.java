// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.RobotRunners;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StructPublisher;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Drivetrain;
import frc.robot.Helpers.AprilTagManager;

public class Robot extends TimedRobot {
    
  public final Drivetrain m_swerve = new Drivetrain();
  public final Field2d m_field = new Field2d();

  public StructPublisher<Pose2d> publisher = NetworkTableInstance.getDefault().getStructTopic("MyPose", Pose2d.struct).publish();

  public final CommandXboxController m_controller = new CommandXboxController(0);
  //private final LEDSubsystem ledSystem = new LEDSubsystem();

  //Refactored Scripts
    public RobotAuto robotAuto;
    public RobotTelo robotTelo;
    public RobotGlobal robotGlobal;
    public AprilTagManager aprilTagManager;

    
    //Controls
    //private Trigger yButton     = m_controller.y(); 
    //private Trigger xButton     = m_controller.x(); 
    //private Trigger aButton     = m_controller.a(); 
    //private Trigger bButton     = m_controller.b(); 
    public Trigger startButton = m_controller.start(); 
    public Trigger backButton  = m_controller.back();
    //private Trigger lbButton    = m_controller.leftBumper();
    //private Trigger rbButton    = m_controller.rightBumper(); 
    //private Trigger lBTrigger   = m_controller.leftTrigger(0.1); 
    //private Trigger rBTrigger   = m_controller.rightTrigger(.1); 
    //private Trigger povUp       = m_controller.povUp();
    //private Trigger povDown     = m_controller.povDown();
    //private Trigger povLeft     = m_controller.povLeft();
    //private Trigger povRight    = m_controller.povRight();

//------------         Global           ------------

  @Override
  public void robotInit() {
    robotAuto = new RobotAuto(this);
    robotTelo = new RobotTelo(this);
    robotGlobal = new RobotGlobal(this);
    aprilTagManager = new AprilTagManager();
    robotAuto.SetUp();
    robotTelo.SetUp();
    robotGlobal.Initialize();
  }

  @Override
  public void robotPeriodic() {
    robotGlobal.Periodic();
  }
  
//------------         AUTO           ------------
  @Override
  public void autonomousInit() {
    robotAuto.Initiate();
  }
  @Override
  public void autonomousPeriodic() {
    robotAuto.Periodic();
  }
  @Override
  public void disabledPeriodic() {
    robotAuto.previewStartPose();
  }
//----------        Teleop            --------------
  @Override
  public void teleopInit() {
    robotTelo.Initiate();
  }
  @Override
  public void teleopPeriodic() {
    robotTelo.Periodic();
  }

}