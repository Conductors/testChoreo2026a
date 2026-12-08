package frc.robot.RobotRunners;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Helpers.PublisherHelper;

public class RobotGlobal {
    private Robot robot;

    public RobotGlobal(Robot robot){
        this.robot = robot;
    }

//--------------  Initialize - Run when robot turned on ------
    public void Initialize(){
        PublisherHelper.InitializePositions(robot);        
    }

//-------------- Periodic - Runs constantly while robot turned on ----
    public void Periodic(){
        CommandScheduler.getInstance().run();

        Pose2d p = robot.m_swerve.getPose();
SmartDashboard.putNumber("Pose X", p.getX());
SmartDashboard.putNumber("Pose Y", p.getY());
SmartDashboard.putNumber("Pose Deg", p.getRotation().getDegrees());

        //Position Updating
        robot.m_swerve.updateOdometry();
        robot.aprilTagManager.UpdateVision(robot.m_swerve.m_odometry, robot.m_swerve.m_gyro.getRotation2d().getDegrees(), robot.m_swerve.m_gyro.getRate());

        //PostData
        PublisherHelper.PublishInputs(robot);
        PublisherHelper.PublishPositions(robot);
        PublisherHelper.PublishSettings(robot);        
    }
}
