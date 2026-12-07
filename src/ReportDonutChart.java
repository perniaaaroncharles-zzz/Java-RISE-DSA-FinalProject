import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import javax.swing.JPanel;
// This draws a circle that shows the returned report percentage.
final class ReportsDonutChart extends JPanel {
    private static final long serialVersionUID = 1L;
    private final App app; 
    ReportsDonutChart(App app) {
        this.app = app;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 125));
    }
    // Draws the returned percentage and caption.
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int diameter = Math.max(0, Math.min(Math.min(getWidth() - 16, getHeight() - 12), 180));
        if (diameter < 18) {
            g.dispose();
            return;
        }
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;
        int returned = app.returnedReportCount();
        int total = app.totalReportCount();
        double rate = total == 0 ? 0 : (double) returned / total;
        int strokeWidth = Math.max(12, diameter / 10);
        int inset = strokeWidth / 2 + 2;
        int ringDiameter = diameter - inset * 2;
        int centerX = x + diameter / 2;
        int centerY = y + diameter / 2;
        g.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(15, 23, 42));
        g.draw(new Arc2D.Double(x + inset, y + inset, ringDiameter, ringDiameter, 0, 360, Arc2D.OPEN));
        if (rate > 0) {
            g.setColor(App.TEAL);
            g.draw(new Arc2D.Double(x + inset, y + inset, ringDiameter, ringDiameter,
                90, -360 * rate, Arc2D.OPEN));
        }
        String percentage = Integer.toString((int) Math.round(rate * 100)) + "%";
        int fontSize = Math.min(38, diameter / 4);
        Font percentFont = new Font("Segoe UI", Font.BOLD, fontSize);
        while (fontSize > 18 && g.getFontMetrics(percentFont).stringWidth(percentage) > ringDiameter - 8) {
            percentFont = new Font("Segoe UI", Font.BOLD, --fontSize);
        }
        g.setFont(percentFont);
        g.setColor(new Color(15, 23, 42));
        int percentageWidth = g.getFontMetrics().stringWidth(percentage);
        String caption = returned + " returned";
        Font captionFont = new Font("Segoe UI", Font.PLAIN, Math.max(10, fontSize / 3));
        g.setFont(captionFont);
        int captionWidth = g.getFontMetrics().stringWidth(caption);
        FontMetrics percentMetrics = g.getFontMetrics(percentFont);
        FontMetrics captionMetrics = g.getFontMetrics(captionFont);
        int textHeight = percentMetrics.getHeight() + captionMetrics.getHeight();
        int percentBaseline = centerY - textHeight / 2 + percentMetrics.getAscent();
        int captionBaseline = percentBaseline + percentMetrics.getDescent() + captionMetrics.getAscent();
        g.setFont(percentFont);
        g.drawString(percentage, centerX - percentageWidth / 2, percentBaseline);
        g.setFont(captionFont);
        g.setColor(new Color(111, 132, 145));
        g.drawString(caption, centerX - captionWidth / 2, captionBaseline);
        g.dispose();
    }
}
