package resolvo.ui.components;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

/** A small, reusable horizontal bar chart for dashboard cards. */
public class DashboardBarChartPanel extends JPanel {

    public static final class Bar {
        private final String label;
        private final int value;
        private final Color color;

        public Bar(String label, int value, Color color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private final List<Bar> bars = new ArrayList<>();

    public DashboardBarChartPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
    }

    public void setBars(List<Bar> values) {
        bars.clear();

        if (values != null) {
            bars.addAll(values);
        }

        rebuild();
    }

    private void rebuild() {
        removeAll();

        if (bars.isEmpty()) {
            JLabel empty = new JLabel("No data available yet.");
            empty.setForeground(new Color(100, 116, 139));
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            add(empty, constraints(0, 0, 1.0, 1.0,
                    new Insets(6, 0, 6, 0)));
            revalidate();
            repaint();
            return;
        }

        int maximum = 1;

        for (Bar bar : bars) {
            maximum = Math.max(maximum, bar.value);
        }

        for (int row = 0; row < bars.size(); row++) {
            Bar bar = bars.get(row);
            JPanel item = new JPanel(new GridBagLayout());
            item.setOpaque(false);

            JLabel label = new JLabel(bar.label);
            label.setForeground(new Color(55, 72, 93));
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            JLabel value = new JLabel(String.valueOf(bar.value));
            value.setForeground(new Color(22, 40, 63));
            value.setFont(new Font("Segoe UI", Font.BOLD, 14));
            value.setHorizontalAlignment(SwingConstants.RIGHT);

            JProgressBar progress = new JProgressBar(0, maximum);
            progress.setValue(bar.value);
            progress.setForeground(bar.color);
            progress.setBackground(new Color(232, 237, 242));
            progress.setBorderPainted(false);
            progress.setStringPainted(false);
            progress.setPreferredSize(new java.awt.Dimension(1, 9));

            item.add(label, constraints(0, 0, 1.0, 0.0,
                    new Insets(0, 0, 6, 12)));
            item.add(value, constraints(1, 0, 0.0, 0.0,
                    new Insets(0, 0, 6, 0)));

            GridBagConstraints progressConstraints =
                    constraints(0, 1, 1.0, 0.0,
                            new Insets(0, 0, 0, 0));
            progressConstraints.gridwidth = 2;
            progressConstraints.fill = GridBagConstraints.HORIZONTAL;
            item.add(progress, progressConstraints);

            GridBagConstraints itemConstraints =
                    constraints(0, row, 1.0, 0.0,
                            new Insets(0, 0,
                                    row == bars.size() - 1 ? 0 : 18,
                                    0));
            itemConstraints.fill = GridBagConstraints.HORIZONTAL;
            add(item, itemConstraints);
        }

        revalidate();
        repaint();
    }

    private GridBagConstraints constraints(
            int x,
            int y,
            double weightX,
            double weightY,
            Insets insets
    ) {
        GridBagConstraints result = new GridBagConstraints();
        result.gridx = x;
        result.gridy = y;
        result.weightx = weightX;
        result.weighty = weightY;
        result.anchor = GridBagConstraints.WEST;
        result.insets = insets;
        return result;
    }
}
