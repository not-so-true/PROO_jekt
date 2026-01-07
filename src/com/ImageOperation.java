import org.opencv.core.Mat;

public abstract class ImageOperation {
    protected final String operationName;
    public boolean completed;
    
    public ImageOperation(String name) {
        this.operationName = name;
    }
    
    public String getName() {
        return operationName;
    }

    public abstract Mat operate(Mat image);
}
