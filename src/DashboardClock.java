import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.BorderFactory;

// This shows the current local time and date.
final class DashboardClock extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("hh:mm:ss a");
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");
    private final JLabel timeLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel dateLabel = new JLabel("", SwingConstants.CENTER);
    private final Timer timer;

    DashboardClock() {
        super(new BorderLayout(0, 2));
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(App.TEAL, 18),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        JLabel heading = new JLabel("LOCAL TIME", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(new Color(111, 132, 145));
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
        timeLabel.setForeground(new Color(15, 23, 42));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(111, 132, 145));
        JPanel center = new JPanel(new BorderLayout(0, 1));
        center.setOpaque(false);
        center.add(timeLabel, BorderLayout.CENTER);
        center.add(dateLabel, BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        updateTime();
        timer = new Timer(1000, event -> updateTime());
    }

    // Starts the clock while the panel is visible.
    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    // Stops the clock when the panel is hidden.
    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    // Updates the displayed time and date.
    private void updateTime() {
        LocalDateTime now = LocalDateTime.now();
        timeLabel.setText(now.format(TIME_FORMAT));
        dateLabel.setText(now.format(DATE_FORMAT));
    }

    // Gives the clock panel a rounded white background.
    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
        g.dispose();
        super.paintComponent(graphics);
    }
}

