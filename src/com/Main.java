
import javax.swing.SwingUtilities;
import org.opencv.core.Core;

public class Main {
    public static void main(String[] args) {
        // odpalenie na Windows
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);

        // odpalenie na Linux
        //System.load("");
        

        SwingUtilities.invokeLater(() -> new EditorFrame("PHOTO EDITOR 3000"));
    }
}