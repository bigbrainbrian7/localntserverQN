import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableEntry;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.NetworkTablesJNI;
import edu.wpi.first.util.CombinedRuntimeLoader;
import java.io.IOException;
import edu.wpi.first.util.WPIUtilJNI;
import gg.questnav.questnav.protos.generated.Data;
import edu.wpi.first.math.proto.Geometry2D;
import edu.wpi.first.math.proto.Geometry2D.*;



public class Program {
    public static void main(String[] args) throws IOException {
        NetworkTablesJNI.Helper.setExtractOnStaticLoad(false);
        WPIUtilJNI.Helper.setExtractOnStaticLoad(false);
        CombinedRuntimeLoader.loadLibraries(Program.class, "wpiutiljni", "wpimathjni", "ntcorejni",
            "cscorejni");
        new Program().run();
    }
    public void run() {
        NetworkTableInstance inst = NetworkTableInstance.getDefault();
        inst.startServer();
        NetworkTable table = inst.getTable("QuestNav");
        NetworkTableEntry frameDataEntry = table.getEntry("FrameData");
        byte[] frameData = frameDataEntry.getRaw(new byte[0]);


        while (true) {
            try {
                Thread.sleep(100); // poll 10x/sec
            } catch (InterruptedException e) { break; }

            byte[] frameBytes = frameDataEntry.getRaw(new byte[0]);

            try {
                Data.ProtobufQuestNavFrameData frame = Data.ProtobufQuestNavFrameData.parseFrom(frameBytes);
                System.out.println("Frame count: " + frame.getFrameCount());
                Geometry2D.ProtobufTranslation2d translation = frame.getPose2D().getTranslation();
                System.out.println("Translation: (" + translation.getX() + ", " + translation.getY() + ")");


            } catch (Exception ex) {
                System.out.println(ex);
            }
        }
    }
}