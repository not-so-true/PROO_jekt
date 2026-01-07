import java.awt.Point;
import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

public class Annotator extends ImageOperation {
    public boolean isAnnotating;

    private String annotationText;
    private org.opencv.core.Point annotationPosition;
    private final OperationListener operationListener;

    public Annotator(String name, OperationListener listener) {
        super(name);
        isAnnotating = false;
        annotationText = "";
        annotationPosition = new org.opencv.core.Point();
        operationListener = listener;
    }

    public void prepareAnnotator() {
        String text = javax.swing.JOptionPane.showInputDialog(operationListener.frame, "Enter annotation text:");
        
        if(text == null) {
            isAnnotating = false;
        }
        else {
            if(text.isEmpty()) {
                isAnnotating = false;
                operationListener.frame.showError("Error annotating: no text provided");
            }
            else {
                isAnnotating = true;
                annotationText = text;
                operationListener.frame.showStatus("Annotating mode enabled. Click to place the annotation.");
            }
        }
    }

    @Override
    public Mat operate(Mat image) {
        Mat editedImage = image.clone();
        Imgproc.putText(editedImage, annotationText, annotationPosition, Imgproc.FONT_HERSHEY_SIMPLEX, 1.0, new Scalar(255, 0, 0), 2);
        
        // zerowanie wartosci po kazdej operacji
        annotationText = "";
        annotationPosition = new org.opencv.core.Point();

        if(!editedImage.empty()) {
            completed = true;
            return editedImage;
        }
        else {
            completed = false;
            return image;
        }
    }

    public void setPoints(java.awt.Point mousePosition, java.awt.Point imagePosition) {
        annotationPosition.x = (double) (mousePosition.x - imagePosition.x);
        annotationPosition.y = (double) (mousePosition.y - imagePosition.y);
    }
}
