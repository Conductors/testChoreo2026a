package frc.robot.Helpers;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.RobotRunners.Robot;

public class PublisherHelper {
    public static void PublishInputs(Robot robot){
        SmartDashboard.putNumber("Controller Left X", robot.m_controller.getLeftX());
        SmartDashboard.putNumber("Controller Left Y", robot.m_controller.getLeftY());
        SmartDashboard.putNumber("Controller Right X", robot.m_controller.getRightX());
        SmartDashboard.putNumber("RightTrigger", robot.m_controller.getRightTriggerAxis());

    }
    public static void PublishSettings(Robot robot){
        SmartDashboard.putBoolean("High Gear Enabled", robot.robotTelo.isHighGear);
        SmartDashboard.putBoolean("isFieldRelative", robot.robotTelo.isFieldRelative);
        SmartDashboard.putData("Auto Choices", robot.robotAuto.m_AutoChooser);  //Sync the Autochooser
    }
    public static void InitializePositions(Robot robot){
        robot.publisher.set(robot.m_swerve.m_odometry.getEstimatedPosition());
         SmartDashboard.putData("Field", robot.m_field);
         
    }
    public static void PublishPositions(Robot robot){
        robot.m_swerve.publishToDashboard();
        SmartDashboard.putNumber("Gyro Angle", robot.m_swerve.m_gyro.getRotation2d().getDegrees());
        SmartDashboard.putNumber("Match Time", DriverStation.getMatchTime());
        SmartDashboard.putData("Command Scheduler", CommandScheduler.getInstance());

        robot.publisher.set(robot.m_swerve.m_odometry.getEstimatedPosition());
        robot.m_field.setRobotPose(robot.m_swerve.m_odometry.getEstimatedPosition());

    }
    
    


}
