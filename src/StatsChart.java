import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import javax.swing.JPanel;
    // This draws the weekly or monthly report chart.
    final class StatsChart extends JPanel {
        private static final long serialVersionUID = 1L;
        private final App app;
        StatsChart(App app) {
            this.app = app;
            setOpaque(false);
            setPreferredSize(new Dimension(540, 140));
        }
    // Builds the chart using the selected report period.
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        int left = 34;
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
        collectChartData(app.deletedStack, start, today, weekly, lost, returned);
        int max = 1;
        for (int i = 0; i < slots; i++) {
            max = Math.max(max, Math.max(lost.getAt(i), returned.getAt(i)));
        }
        g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        for (int tick = 0; tick <= 4; tick++) {
            int y = top + plotHeight - tick * plotHeight / 4;
            int value = (int) Math.round((double) max * tick / 4);
            g.setColor(new Color(230, 238, 240));
            g.drawLine(left, y, left + plotWidth, y);
            g.setColor(App.MUTED);
            g.drawString(Integer.toString(value), 8, y + 4);
        }
        int groupWidth = Math.max(1, plotWidth / slots);
        int barWidth = Math.max(5, Math.min(20, (groupWidth - 8) / 2));
        int baseY = top + plotHeight;
        for (int i = 0; i < slots; i++) {
            int groupX = left + i * groupWidth;
            int pairWidth = barWidth * 2 + 4;
            int barX = groupX + (groupWidth - pairWidth) / 2;
            int lostHeight = (int) Math.round((double) lost.getAt(i) * plotHeight / max);
            int returnedHeight = (int) Math.round((double) returned.getAt(i) * plotHeight / max);
            g.setColor(App.TEAL);
            if (lostHeight > 0) {
                g.fillRoundRect(barX, baseY - Math.max(barWidth, lostHeight), barWidth,
                    Math.max(barWidth, lostHeight), barWidth, barWidth);
            }
            g.setColor(new Color(249, 115, 22));
            if (returnedHeight > 0) {
                g.fillRoundRect(barX + barWidth + 4, baseY - Math.max(barWidth, returnedHeight), barWidth,
                    Math.max(barWidth, returnedHeight), barWidth, barWidth);
            }
            LocalDate labelDate = weekly ? start.plusWeeks(i) : start.plusMonths(i);
            String label = weekly ? labelDate.format(DateTimeFormatter.ofPattern("MMM d"))
                : labelDate.format(DateTimeFormatter.ofPattern("MMM"));
            g.setColor(App.MUTED);
            int labelWidth = g.getFontMetrics().stringWidth(label);
            g.drawString(label, groupX + (groupWidth - labelWidth) / 2, height - 8);
        }
        g.dispose();
    }
    // Reads report details and adds them to the chart totals.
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
