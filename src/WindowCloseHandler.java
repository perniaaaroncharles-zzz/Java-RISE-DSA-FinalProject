import java.io.IOException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JOptionPane;

// This saves item data and closes the app safely.
final class WindowCloseHandler extends WindowAdapter {
    private final App app;

    WindowCloseHandler(App app) {
        this.app = app;
    }

    // Saves changes before closing the app.
    @Override
    public void windowClosing(WindowEvent event) {
        try {
            app.saveData();
            app.frame.dispose();
        } catch (IOException exception) {
            int choice = JOptionPane.showConfirmDialog(app.frame,
                "Could not save your data:\n" + exception.getMessage()
                    + "\n\nClose without saving?",
                "Save failed", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                app.frame.dispose();
            }
        }
    }
}
