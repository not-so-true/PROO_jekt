
import org.opencv.core.Mat;
import org.opencv.core.Core;

public class Rotator extends ImageOperation {

    public Rotator(String name) {
        super(name);
    }

    @Override
    public Mat operate(Mat image) {
        Mat editedImage = new Mat();
        Core.rotate(image, editedImage, Core.ROTATE_90_CLOCKWISE);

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
