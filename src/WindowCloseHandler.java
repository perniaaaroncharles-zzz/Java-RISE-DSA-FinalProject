import java.io.IOException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JOptionPane;

final class WindowCloseHandler extends WindowAdapter {
    private final App app;

    WindowCloseHandler(App app) {
        this.app = app;
    }

    @Override
    public void windowClosing(WindowEvent event) {
        try {