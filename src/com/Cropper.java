import java.awt.Point;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import java.awt.Rectangle;

public class Cropper extends ImageOperation {
    public boolean isCropping;

    private org.opencv.core.Point startPoint;
    private org.opencv.core.Point endPoint;
    private Rectangle cropRectangle;
    private final OperationListener operationListener;

    public Cropper(String name, OperationListener listener) {
        super(name);
        isCropping = false;
        startPoint = new org.opencv.core.Point();
        endPoint = new org.opencv.core.Point();
        cropRectangle = new Rectangle();
        operationListener = listener;
    }
    
    public void prepareCropper() {
        isCropping = true;
        operationListener.frame.showStatus("Cropping mode enabled. Click and drag to select area.");
    }

    @Override
    public Mat operate(Mat image) {
        if(cropRectangle == null || cropRectangle.isEmpty()) {
            operationListener.frame.showError("Error cropping: no shape provided");
            completed = false;
            return image;
        }

        int x = Math.max(0, Math.min(cropRectangle.x, image.cols() - 1));
        int y = Math.max(0, Math.min(cropRectangle.y, image.rows() - 1));
        int width = Math.min(cropRectangle.width, image.cols() - x);
        int height = Math.min(cropRectangle.height, image.rows() - y);
            
        if (width <= 0 || height <= 0 || x + width > image.cols() || y + height > image.rows()) {
            System.err.println("Error cropping: invalid dimensions after adjustment");
            completed = false;
            return image;
        }

        Mat editedImage = new Mat(); 
        editedImage = new Mat(image, new Rect(x, y, width, height));

        // zerowanie wartosci po kazdej operacji
        startPoint = new org.opencv.core.Point();
        endPoint = new org.opencv.core.Point();
        cropRectangle = new Rectangle();

        if(!editedImage.empty()) {
            completed = true;
            return editedImage;
        }
        else {
            completed = false;
            return image;
        }
    }

    public void setStartPoint(java.awt.Point start, java.awt.Point imagePosition) {
        startPoint.x = (double) (start.x - imagePosition.x);
        startPoint.y = (double) (start.y - imagePosition.y);
    }

    public Rectangle getCropRectangle() {
        return cropRectangle;
    }

    public java.awt.Point getCropStartPoint() {
        int x = (int) startPoint.x;
        int y = (int) startPoint.y;
        return new java.awt.Point(x,y);
    }

    public java.awt.Point getCropEndPoint() {
        int x = (int) endPoint.x;
        int y = (int) endPoint.y;
        return new java.awt.Point(x,y);
    }

    public void updateCropArea(java.awt.Point end, java.awt.Point imagePosition) {
        if(startPoint != null) {
            endPoint.x = (double) (end.x - imagePosition.x);
            endPoint.y = (double) (end.y - imagePosition.y);
            
            int x = (int) Math.min(startPoint.x, endPoint.x);
            int y = (int) Math.min(startPoint.y, endPoint.y);
            int width = (int) Math.abs(startPoint.x - endPoint.x);
            int height = (int) Math.abs(startPoint.y - endPoint.y);

            cropRectangle.setBounds(x, y, width, height);
        }
    }
}
