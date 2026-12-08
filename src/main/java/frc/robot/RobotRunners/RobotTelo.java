package frc.robot.RobotRunners;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants;

public class RobotTelo {
    private Robot robot;

    public boolean isHighGear = false;
    public boolean isFieldRelative = false;


    // Slew rate limiters to make joystick inputs more gentle; Passing in "3" means 1/3 sec from 0 to 1.
    private final SlewRateLimiter m_xspeedLimiter = new SlewRateLimiter(3);
    private final SlewRateLimiter m_yspeedLimiter = new SlewRateLimiter(3);
    private final SlewRateLimiter m_rotLimiter = new SlewRateLimiter(3);

    
    

//--------------        Constructor            --------------------

    public RobotTelo(Robot robot){
        this.robot = robot;
    }

//--------------        SetUp - On code bootup            --------------------
    public void SetUp(){
        
    }   

//--------------        INITIATE - On Teleop Start       ------------------
    public void Initiate(){   

        if (robot.robotAuto.m_autonomousCommand != null) {  //Stops Auto
            robot.robotAuto.m_autonomousCommand.cancel();
        }

        //Set Up Buttons
        robot.backButton.onTrue(shiftGears()); 
        robot.startButton.onTrue(changeIsFieldRelative());
        
        //Example Set Ups
        //aButton.onTrue(turnTorwardAprilTag(m_AprilTagSelected.getSelected()));   
        //lBTrigger.whileTrue(new setClawSpeed(0.5, m_AlgaeGrabber))
        //          .onFalse(new setClawSpeed(0, m_AlgaeGrabber));
        
   
    }
//--------------        PERIODIC - Repeated During Telo      --------------------
    public void Periodic(){        
        HandelMovement();
        
    }


//--------------        Helper Functions                  -------------
    private void HandelMovement(){
        //Set Gear
        double l_MaxSpeed = isHighGear?Constants.kMaxRobotSpeed:Constants.kMaxRobotSpeedLowGear;
        double l_MaxAngSpeed = isHighGear?Constants.kMaxRobotAngularSpeed:Constants.kMaxRobotAngularSpeedLowGear;
        
        //Calculate Change In Position
        final var xSpeed =
            -m_xspeedLimiter.calculate(MathUtil.applyDeadband(robot.m_controller.getLeftY(), 0.1))
            * l_MaxSpeed;
        SmartDashboard.putNumber("xSpeed", xSpeed);

        final var ySpeed =
            -m_yspeedLimiter.calculate(MathUtil.applyDeadband(robot.m_controller.getLeftX(), 0.1))
            * l_MaxSpeed;
        SmartDashboard.putNumber("ySpeed", ySpeed);

        final var rot =
            -m_rotLimiter.calculate(MathUtil.applyDeadband(robot.m_controller.getRightX(), 0.1))
            * l_MaxAngSpeed;
        SmartDashboard.putNumber("rot", rot);

        robot.m_swerve.drive(xSpeed, ySpeed, rot, isFieldRelative, robot.getPeriod()); 

    }


    public Command shiftGears() {
        return Commands.sequence(
            new InstantCommand(() -> isHighGear=!isHighGear)
        );
    }
    public Command changeIsFieldRelative() {
        return Commands.sequence(
            new InstantCommand(() -> isFieldRelative=!isFieldRelative)
    );
}
}
