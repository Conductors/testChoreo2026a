package frc.robot;

import choreo.auto.AutoFactory;
import choreo.auto.AutoRoutine;
import choreo.auto.AutoTrajectory;
import choreo.trajectory.Trajectory;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import frc.robot.Helpers.CommandHelpers;
import frc.robot.RobotRunners.Robot;
import edu.wpi.first.wpilibj2.command.Command;

public class Autos {
    private final Drivetrain swerve;
    private final AutoFactory autoFactory;

    public Autos(Drivetrain swerve){
        this.swerve = swerve;

        autoFactory = new AutoFactory(
            swerve::getPose, 
            swerve::resetPose, 
            swerve::followTrajectory,
             true, 
             swerve);

    }

    public Command testPath(Robot robot){   
        return Commands.sequence(
            autoFactory.resetOdometry("TestPath"),
            autoFactory.trajectoryCmd("TestPath"),
            new InstantCommand(() -> CommandHelpers.stopMovemnt(robot)).repeatedly().withTimeout(.5)
        );
    }
}
