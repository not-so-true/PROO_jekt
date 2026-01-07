
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JToolBar;

public class Toolbar extends JToolBar {
    public Toolbar(ActionListener listener) {
        setFloatable(false);
        addButton("LOAD", listener);
        addButton("ROTATE", listener);
        addButton("FLIP", listener);
        addButton("CROP", listener);
        addButton("ANNOTATE", listener);
        addButton("COLLAGE", listener);
        addButton("EXPORT", listener);
        addButton("UNDO", listener);
        addButton("REDO", listener);
    }

    private void addButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setActionCommand(text);
        button.addActionListener(listener);
        add(button);
    }

}
