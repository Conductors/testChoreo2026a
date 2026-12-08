package frc.robot.Helpers;

import java.util.*;

import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.estimator.SwerveDrivePoseEstimator;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.wpilibj.Timer;
import frc.robot.Helpers.LimelightHelpers.PoseEstimate;
import frc.robot.Helpers.LimelightHelpers.RawFiducial;

public class AprilTagManager {
    public static final String[] LimeLight_Names = {
        ""
    };

    private static final double Max_Angular_Rate_Per_Second = 720.0;
    private static final double Max_Translation_Error_Meters = 1.0;

    private static final double Max_Frame_Age_Seconds = .5;
    private static final double Max_Future_Time_Seconds = .03;

    private static final double Base_XY_Std_Dev = .2;
    private static final double Distance_Coefficient = .04;
    private static final double min_XY_Std_Dev = .1;
    private static final double Max_XY_Std_Dev = 1.5;

    private final Map<String, RawFiducial[]> aprilTags = new HashMap<>();
    private final Map<String, Double> lastTimestamps = new HashMap<>();
    private final Map<String, String> rejectionReasons = new HashMap<>();

      

      public void UpdateVision(SwerveDrivePoseEstimator poseEstimator, double gyroYawDeg, double gyroRateDegPerSec){
        if (Math.abs(gyroRateDegPerSec) > Max_Angular_Rate_Per_Second){
            RejectAll("Angular velocity too high");
            return;
        }

        for (String cameraName : LimeLight_Names){

            LimelightHelpers.SetRobotOrientation(
                cameraName,
                gyroYawDeg,
                gyroRateDegPerSec,
                0.0, 0.0,
                0.0, 0.0
            );
        

            LimelightHelpers.PoseEstimate estimate = LimelightHelpers.getBotPoseEstimate_wpiBlue_MegaTag2(cameraName);
            
            if (estimate == null || estimate.pose == null){
                reject(cameraName, "No Pose estimate");
                continue;
            }

            if (estimate.rawFiducials != null){
                aprilTags.put(cameraName, estimate.rawFiducials.clone());
            }

            if (!validFrame(estimate, cameraName)){
                continue;
            }

            Optional<Pose2d> historicalPose = poseEstimator.sampleAt(estimate.timestampSeconds);
            if (historicalPose.isEmpty()){
                reject(cameraName, "No historical pose avaliable");
                continue;
            }

            double translationError = historicalPose.get().getTranslation().getDistance(estimate.pose.getTranslation());

            if (translationError > Max_Translation_Error_Meters){
                reject(cameraName, "Pose disagreement");
                continue;
            }

            double xyStdDev = calculateXYstdDev( estimate, cameraName);

            poseEstimator.addVisionMeasurement(
                estimate.pose, 
                estimate.timestampSeconds,
                VecBuilder.fill(xyStdDev,
                xyStdDev,
                9999999)
            );

            rejectionReasons.put(cameraName, "Accepted");
        }
      }
      private boolean validFrame(PoseEstimate estimate, String cameraName){
        if (estimate.tagCount <= 0){
            reject(cameraName, "No AprilTags detected");
            return false;
        }

        if (estimate.rawFiducials == null || estimate.rawFiducials.length == 0){
            reject(cameraName, "No raw fiducial data");
            return false;
        }

        if(!Double.isFinite(estimate.timestampSeconds) ||
           !Double.isFinite(estimate.avgTagDist) ||
           !Double.isFinite(estimate.pose.getX()) ||
           !Double.isFinite(estimate.pose.getY()) ){
            reject(cameraName, "Invalid numeric measurmenets");
            return false;
        }

        if (estimate.avgTagDist < 0.0){
            reject(cameraName, "Invalid tag distance");
            return false;
        }

        lastTimestamps.put(cameraName, estimate.timestampSeconds);
        
        double age = Timer.getFPGATimestamp() - estimate.timestampSeconds;

        if (age > Max_Frame_Age_Seconds){
            reject(cameraName, "Frame too old");
            return false;
        }
        if (age < -Max_Future_Time_Seconds){
            reject(cameraName, "INvalid Predicted Future TimeStamp");
            return false;
        }

        return true;
      }

      private double calculateXYstdDev(PoseEstimate estimate, String cameraName){
        double distance = estimate.avgTagDist;

        double stdDev = Base_XY_Std_Dev + Distance_Coefficient * distance * distance;

        return Math.max(min_XY_Std_Dev, Math.min(stdDev, Max_XY_Std_Dev));
      }

      private void reject(String cameraName, String reason){
        rejectionReasons.put(cameraName, reason);
      }
      private void RejectAll(String reason){
        for (String cameraName : LimeLight_Names){
            reject(cameraName, reason);
        }
      }

      public Map<String, String> getRejectionReasons(){
        return new HashMap<>(rejectionReasons);
      }
}
