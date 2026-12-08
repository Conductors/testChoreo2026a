package frc.robot.RobotRunners;
import choreo.Choreo;
import choreo.trajectory.SwerveSample;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Autos;
import frc.robot.Constants;
import frc.robot.Helpers.CommandHelpers;

public class RobotAuto {
    private Robot robot;
    private final Autos autos;
    private final SendableChooser<Command> autoChooser = new SendableChooser<>();

    public Command m_autonomousCommand;
   // private String m_autoSelected;  Old AutoSystem

    public final SendableChooser<String> m_AutoChooser = new SendableChooser<>();



//--------------        Constructor     ------------------------------
    public RobotAuto(Robot robot){ 
        this.robot = robot;
        autos = new Autos(robot.m_swerve);
    }
    
//--------------        SetUp - On code bootup            --------------------
    public void SetUp(){
        
        //Choreo
        autoChooser.setDefaultOption("Do Nothing", Commands.none());
        autoChooser.addOption("Test Choreo Path", autos.testPath(robot));

        SmartDashboard.putData("Autonomous Selection", autoChooser);

        //Old AutoSystem
        /* 
        m_AutoChooser.setDefaultOption("None", Constants.AutoConstants.kAutoProgram[0]);
        m_AutoChooser.addOption("Auto 1", Constants.AutoConstants.kAutoProgram[1]);
        m_AutoChooser.addOption("Auto 2", Constants.AutoConstants.kAutoProgram[2]);
        m_AutoChooser.addOption("Auto 3", Constants.AutoConstants.kAutoProgram[3]);
        SmartDashboard.putData("Auto Choices", m_AutoChooser);  //Sync the Autochooser
        */
    }

//--------------        INITIATE - On autonomous Start       ------------------
    public void Initiate(){

        // m_autoSelected = m_AutoChooser.getSelected(); Old Auto System
        m_autonomousCommand = getAutonomousCommand();

        // schedule the autonomous command 
        if (m_autonomousCommand != null) {

            m_autonomousCommand.schedule();
        }
    }
//--------------        PERIODIC - Repeated During Auto      --------------------
    public void Periodic(){        

    }

    public void previewStartPose() {
    boolean isRed = DriverStation.getAlliance()
            .map(a -> a == DriverStation.Alliance.Red).orElse(false);

        Choreo.<SwerveSample>loadTrajectory("Design2")
            .flatMap(t -> t.getInitialPose(isRed))
            .ifPresent(robot.m_swerve::resetPose);
    }
//--------------        Helper Functions                  -------------
    public Command getAutonomousCommand() {

        return autoChooser.getSelected();

        /* 
        Command temp = new Command() {};
        switch (m_autoSelected) {
        case "None":
            break;
        case "Auto 1":
            temp = Commands.sequence(
            new InstantCommand(() -> CommandHelpers.resetOdoCommand(robot)),
            CommandHelpers.driveStraight(1, robot));
            break;
        case "Auto 2":
            temp = Commands.sequence(
            new InstantCommand(() -> CommandHelpers.resetOdoCommand(robot)),
            new InstantCommand(() -> System.out.println("Command 1:")),
            CommandHelpers.driveStraight(1, robot),
            new InstantCommand(() -> System.out.println("Stop & wait  .5 seconds")),
            new InstantCommand(() -> CommandHelpers.stopMovemnt(robot)).repeatedly().withTimeout(.5),
            new InstantCommand(() -> System.out.println("Done !")));
            break;
        case "Auto 3":
            temp = Commands.sequence(
            new InstantCommand(() -> CommandHelpers.resetOdoCommand(robot)),
            new InstantCommand(() -> System.out.println("Command 1:")),
            CommandHelpers.driveToPosition(new Pose2d(0, 0, new Rotation2d(Math.PI/2)), robot),
            new InstantCommand(() -> System.out.println("Stop & wait  .5 seconds")),
            new InstantCommand(() -> CommandHelpers.stopMovemnt(robot)).repeatedly().withTimeout(.5),
            new InstantCommand(() -> System.out.println("Done !")));
            break;
        
        default:
            break;
        }
        return temp;
        */
    }
 
}
