import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.DayofWeek;
import java.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import javax.swing.JPanel;


final class StatsChart extends JPanel {
    private static final long serialVersionUID = 1L;
    private final App app;

    StatsChart(App app) {
        this.app = app;
        setOpaque(false);
        setPreferredSize(new Dimension(620, 190));
    }
 @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        int left = 42;
        int right = 18;
        int top = 14;
        int bottom = 32;
        int plotWidth = Math.max(1, width - left - right);
        int plotHeight = Math.max(1, height - top - bottom);
        boolean weekly = app.chartPeriod == null || "Weekly".equals(app.chartPeriod.getSelectedItem());
       int slots = weekly ? 8 : 6;
        LocalDate today = LocalDate.now();
        LocalDate start = weekly
            ? today.with(DayOfWeek.MONDAY).minusWeeks(slots - 1)
            : today.withDayOfMonth(1).minusMonths(slots - 1);
        CountStack lost = app.createCountStack(slots);
        CountStack returned = app.createCountStack(slots);
        collectChartData(app.mainStack, start, today, weekly, lost, returned);
        collectChartData(app.archiveStack, start, today, weekly, lost, returned);
        collectChartData(app.deletedStack, start, today, weekly, lost,
        int max = 1;
        for (int i = 0; i < slots; i++) {
            max = Math.max(max, Math.max(lost.getAt(i), returned.getAt(i)));
        }

        g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (int tick = 0; tick <= 4; tick++) {
            int y = top + plotHeight - tick * plotHeight / 4;
            int value = (int) Math.round((double) max * tick / 4);
            g.setColor(new Color(230, 238, 240));
            g.drawLine(left, y, left + plotWidth, y);
            g.setColor(App.MUTED);
            g.drawString(Integer.toString(value), 8, y + 4);
        }

        drawLine(g, lost, slots, max, left, top, plotWidth, plotHeight, App.TEAL);
        drawLine(g, returned, slots, max, left, top, plotWidth, plotHeight, App.BLUE);
        for (int i = 0; i < slots; i++) {
            LocalDate labelDate = weekly ? start.plusWeeks(i) : start.plusMonths(i);
            String label = weekly ? labelDate.format(DateTimeFormatter.ofPattern("MMM d"))
                : labelDate.format(DateTimeFormatter.ofPattern("MMM"));
            int x = left + (slots == 1 ? 0 : i * plotWidth / (slots - 1));
            g.setColor(App.MUTED);
            g.drawString(label, x - 15, height - 8);
        }
        g.dispose();
    }

        private void drawLine(Graphics2D g, CountStack values, int slots, int max,
            int left, int top, int plotWidth, int plotHeight, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int previousX = 0;
        int previousY = 0;


        for (int i = 0; i < slots && !values.isEmpty(); i++) {
            int x = left + (slots == 1 ? 0 : i * plotWidth / (slots - 1));
            int y = top + plotHeight - (int) Math.round((double) values.pop() * plotHeight / max);
            if (i > 0) g.drawLine(previousX, previousY, x, y);
            g.fillOval(x - 4, y - 4, 8, 8);
            previousX = x;
            previousY = y;
        }
    }
        private void collectChartData(ItemStack stack, LocalDate start, LocalDate today,
            boolean weekly, CountStack lost, CountStack returned) {
        ItemNode item;

         while ((item = stack.pop()) != null) {
            try {
                LocalDate reported = LocalDate.parse(item.date.length() >= 10
                    ? item.date.substring(0, 10) : item.date);
                if ("LOST".equals(item.reportType)) increment(reported, start, today, weekly, lost);
            } catch (DateTimeParseException ignored) {
            }
            if ("Returned".equals(item.status)) {
                String returnedDate = item.returnedDate.isEmpty() ? item.date : item.returnedDate;
                if (returnedDate.length() >= 10) returnedDate = returnedDate.substring(0, 10);
                try {
                    increment(LocalDate.parse(returnedDate), start, today, weekly, returned);
                } catch (DateTimeParseException ignored) {
                }
            }
            app.tempStack.push(item);
        }
        while ((item = app.tempStack.pop()) != null) stack.push(item);
    }
         private void increment(LocalDate date, LocalDate start, LocalDate today,
            boolean weekly, CountStack values) {
        if (date.isBefore(start) || date.isAfter(today)) return;
        long index = weekly
            ? ChronoUnit.WEEKS.between(start.with(DayOfWeek.MONDAY), date.with(DayOfWeek.MONDAY))
            : ChronoUnit.MONTHS.between(start.withDayOfMonth(1), date.withDayOfMonth(1));
        if (index >= 0 && index < values.size()) values.incrementAt((int) index);
    }
}
