
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;

public class EditorFrame extends JFrame {
    private final Toolbar toolbar;
    private final JLabel imageHolder;
    private final OperationListener operationListener;

    public EditorFrame(String windowName) {
        super(windowName);

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1380, 820);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());

        imageHolder = new JLabel("", JLabel.CENTER);
        operationListener = new OperationListener(this, imageHolder);
        toolbar = new Toolbar(operationListener);

        this.add(toolbar, BorderLayout.NORTH);
        this.add(new JScrollPane(imageHolder), BorderLayout.CENTER);

        this.setVisible(true);
    }

    public void showStatus(String message) {
        imageHolder.setText(message);
        imageHolder.setHorizontalTextPosition(JLabel.CENTER);
        imageHolder.setVerticalTextPosition(JLabel.BOTTOM);
    }

    public void showError(String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if(operationListener.cropper.isCropping) {
            Point frameLocation = this.getLocationOnScreen();
            Point labelLocation = imageHolder.getLocationOnScreen();

            int labelWidth = imageHolder.getWidth();
            int labelHeight = imageHolder.getHeight();
            Dimension imageDimension = operationListener.getImageDimension();

            int frameOffsetX = labelLocation.x - frameLocation.x;
            int frameOffsetY = labelLocation.y - frameLocation.y;
            int imageOffsetX = (labelWidth - imageDimension.width) / 2;
            int imageOffsetY = (labelHeight - imageDimension.height) / 2;
            java.awt.Point cropStart = operationListener.cropper.getCropStartPoint();
            java.awt.Point cropEnd = operationListener.cropper.getCropEndPoint();

            int x = cropStart.x + frameOffsetX + imageOffsetX;
            int y = cropStart.y + frameOffsetY + imageOffsetY;
            int width = cropEnd.x - cropStart.x;
            int height = cropEnd.y - cropStart.y;
            
            if (width < 0) {
                x += width;
                width = -width;
            }
            if (height < 0) {
                y += height;
                height = -height;
            }
            
            g.setColor(Color.RED);
            g.drawRect(x, y, width, height);
        }
    }
}

