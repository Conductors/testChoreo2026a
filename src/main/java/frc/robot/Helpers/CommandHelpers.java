package frc.robot.Helpers;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.RobotRunners.Robot;
import frc.robot.commands.driveSidewaysPID;
import frc.robot.commands.driveSpinwaysPID;
import frc.robot.commands.driveStraightPID;
import frc.robot.commands.driveToPositionPID;

public class CommandHelpers {
    public static Command driveStraight(double dist, Robot robot) {
    return new driveStraightPID(dist, robot.getPeriod(), robot.m_swerve);
  }
    
  public static Command driveSideways(double dist, Robot robot) {
    return new driveSidewaysPID(dist, robot.getPeriod(), robot.m_swerve);
  }

  public static Command driveSpinways(double angle, Robot robot) {
    return new driveSpinwaysPID(angle, robot.getPeriod(), robot.m_swerve);
  }

  public static Command driveToPosition(Pose2d position, Robot robot) {
    return new driveToPositionPID(position, robot.getPeriod(), robot.m_swerve);
  }
  public static void resetOdoCommand(Robot robot){
    robot.m_swerve.resetOdometry(new Pose2d(0,0, new Rotation2d(0)));
  }
  public static void stopMovemnt(Robot robot){
    robot.m_swerve.drive(0,0,0,false, robot.getPeriod());
  }
  


}
