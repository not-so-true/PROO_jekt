
import org.opencv.core.Mat;
import org.opencv.core.Core;

public class Flipper extends ImageOperation {

    public Flipper(String name) {
        super(name);
    }

    @Override
    public Mat operate(Mat image) {
        Mat editedImage = new Mat();
        Core.flip(image, editedImage, 1);
        
        if(!editedImage.empty()) {
            completed = true;
            return editedImage;
        }
        else {
            completed = false;
            return image;
        }
    }
}