import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Stack;
import java.util.List;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.Point;
import java.awt.Rectangle;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

public class OperationListener implements ActionListener {
    private Mat image;
    private BufferedImage displayedImage;
    
    public final EditorFrame frame;
    private final JLabel imageHolder;
    private final Dimension maxDimension;

    private final Rotator rotator;
    private final Flipper flipper;
    public final Cropper cropper; // wymagany dostep z EditorFrame
    private final Annotator annotator;
    private final Collage collage;

    private final Stack<Mat> undoStack;
    private final Stack<Mat> redoStack;

    public OperationListener(EditorFrame frame, JLabel imageHolder) {
        super();

        this.frame = frame;
        this.imageHolder = imageHolder;

        image = new Mat();

        // maksymalny wymiar wczytywanych obrazow 
        maxDimension = new Dimension(1280, 720);

        // inicjalizacja narzedzi
        rotator = new Rotator("rotat");
        flipper = new Flipper("flipp");
        cropper = new Cropper("cropp", this);
        annotator = new Annotator("annotat", this);
        collage = new Collage();

        // stosy historii operacji
        undoStack = new Stack<>();
        redoStack = new Stack<>();

        initializeMouseListeners();
    }
    

    @Override
    public void actionPerformed(ActionEvent action) {
        switch (action.getActionCommand()) {
            case "LOAD":
                loadImage();
                break;
            case "ROTATE":
                doSTH(rotator);
                break;
            case "FLIP":
                doSTH(flipper);
                break;
            case "CROP":
                cropper.prepareCropper();
                break;
            case "ANNOTATE":
                annotator.prepareAnnotator();
                break;
            case "COLLAGE":
                //createCollage();
                break;
            case "EXPORT":
                exportImage();
                break;
            case "UNDO":
                undo();
                break;
            case "REDO":
                redo();
                break;
        }
    }
    


    // obsluga actionPerformed

    private void doSTH(ImageOperation imageOperation) {
        if (image.empty())
            frame.showError("Error " + imageOperation.getName() + "ing: no image");
        else {
            undoStack.push(image.clone());
            redoStack.clear(); 

            image = imageOperation.operate(image);
            
            if(imageOperation.completed) {
                updateImage();
                frame.showStatus("Image " + imageOperation.getName() + "ed.");

                imageOperation.completed = false;
            }
        }
    }
    
    private void undo() {
        if (!undoStack.isEmpty()) {
            redoStack.push(image.clone());
            image = undoStack.pop();
            updateImage();
            frame.showStatus("Undo operation performed.");
        } else
            frame.showError("No more actions to undo.");
    }

    private void redo() {
        if (!redoStack.isEmpty()) {
            undoStack.push(image.clone());
            image = redoStack.pop();
            updateImage();
            frame.showStatus("Redo operation performed.");
        } else 
            frame.showError("No more actions to redo.");
    }

    private void loadImage() {
        JFileChooser fileChooser = new JFileChooser();

        if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File file;
            try {
                file = fileChooser.getSelectedFile();

                if (file != null)
                    image = Imgcodecs.imread(file.getAbsolutePath());
                else
                    throw new IOException("incorret path");
            } catch (Exception ex) {
                frame.showError("Error getting image: " + ex.getMessage());
                return;
            }

            if (!image.empty()) {
                changeSize();
                updateImage();
                frame.showStatus("Loaded image: " + file.getName());
            } else {
                frame.showError("Error loading image: empty image");
                return;
            }
        }

        undoStack.clear();
        redoStack.clear();
    }
    
    private void exportImage() {
        if (image.empty())
            frame.showError("Error exporting: no image");
        else {  
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File("editedPhoto.png"));
            if (fileChooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file;
                try {
                    file = fileChooser.getSelectedFile();

                    if (file != null)
                        Imgcodecs.imwrite(file.getAbsolutePath(), image);
                    else
                        throw new IOException("incorret path");
                } catch (Exception ex) {
                    frame.showError("Error exporting image: " + ex.getMessage());
                    return;
                }

                frame.showStatus("Exported image to: " + file.getAbsolutePath());
            }
        }
    }

    private void createCollage() {
        image = null;
        displayedImage = null;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();
            List<Mat> images = new ArrayList<>();
            List<String> captions = new ArrayList<>();

            for (File file : selectedFiles) {
                Mat img = Imgcodecs.imread(file.getAbsolutePath());
                if (!img.empty()) {
                    images.add(img);
                    String caption = javax.swing.JOptionPane.showInputDialog(frame,
                            "Enter caption for " + file.getName() + ":");
                    captions.add(caption != null ? caption : "");
                } else
                    frame.showError("Error loading image: " + file.getName());
            }

            collage.operate(images, captions);
        }
    }



    // obsluga zdjecia

    public Point getImagePosition() {
        int x = (imageHolder.getWidth() - displayedImage.getWidth()) / 2;
        int y = (imageHolder.getHeight() - displayedImage.getHeight()) / 2;
        
        return new Point(x, y);
    }

    public Dimension getImageDimension() {
        int width = displayedImage.getWidth();
        int height = displayedImage.getHeight();

        return new Dimension(width, height);
    }

    private void updateImage() {
        matToBuffered(image);
        imageHolder.setIcon(new ImageIcon(displayedImage));
    }

    private void changeSize() {
        double widthRatio =  (double) maxDimension.width / (double) image.width();
        double heightRatio = (double) maxDimension.height / (double) image.height();

        // wybieramy mniejsza proporcje, aby obraz miescil sie w obu wymiarach
        double scale = Math.min(widthRatio, heightRatio);

        // brak zmiany jesli obraz jest juz mniejszy
        if (scale >= 1.0)
            return;

        double newWidth = image.width() * scale;
        double newHeight = image.height() * scale;

        Imgproc.resize(image, image, new Size(newWidth, newHeight), 0, 0, Imgproc.INTER_AREA);
    }
    
    private void matToBuffered(Mat mat) {
        Mat matTemp = new Mat();
        Imgproc.cvtColor(mat, matTemp, Imgproc.COLOR_BGR2RGB);

        int width = matTemp.cols();
        int height = matTemp.rows();
        int channels = matTemp.channels();

        byte[] data = new byte[width * height * channels];
        matTemp.get(0, 0, data);

        displayedImage = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        displayedImage.getRaster().setDataElements(0, 0, width, height, data);
        
        matTemp.release(); 
    }
    
    

    // dodatkowe konfiguracje

    private void initializeMouseListeners() {
        imageHolder.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (annotator.isAnnotating) {
                    annotator.isAnnotating = false;
                    annotator.setPoints(e.getPoint(), getImagePosition());
                    doSTH(annotator);
                }
                else if (cropper.isCropping) {
                    cropper.setStartPoint(e.getPoint(), getImagePosition());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (cropper.isCropping) {
                    cropper.isCropping = false;
                    doSTH(cropper);
                }
            }
        });

        imageHolder.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (cropper.isCropping) {
                    cropper.updateCropArea(e.getPoint(), getImagePosition());
                    frame.repaint();
                }
            }
        });
    }
}