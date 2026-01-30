package epidemic;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EpidemicSwingChart extends JPanel {

    private final List<Integer> sData = new ArrayList<>();
    private final List<Integer> iData = new ArrayList<>();
    private final List<Integer> rData = new ArrayList<>();

    private final int marginLeft = 50;
    private final int marginBottom = 40;
    private final int marginTop = 20;
    private final int marginRight = 120;

    public EpidemicSwingChart() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
    }

    // adding data and updating the chart
    public void addData(int s, int i, int r) {
        sData.add(s);
        iData.add(i);
        rData.add(r);
        repaint();
    }

    // creating a Swing window
    public static EpidemicSwingChart createAndShow() {
        JFrame frame = new JFrame("SIRS Epidemic Simulation");
        EpidemicSwingChart panel = new EpidemicSwingChart();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        return panel;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (sData.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int steps = sData.size();

        // Y-axis scale
        int maxVal = Math.max(
                sData.stream().max(Integer::compareTo).orElse(1),
                Math.max(iData.stream().max(Integer::compareTo).orElse(1),
                        rData.stream().max(Integer::compareTo).orElse(1))
        );

        int plotWidth = width - marginLeft - marginRight;
        int plotHeight = height - marginBottom - marginTop;

        //  drawing the axes
        g2.setColor(Color.BLACK);
        g2.drawLine(marginLeft, marginTop, marginLeft, height - marginBottom); // Y
        g2.drawLine(marginLeft, height - marginBottom, width - marginRight, height - marginBottom); // X

        // ticks on the X axis (steps)
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        int xDivs = Math.min(10, steps);
        for (int i = 0; i <= xDivs; i++) {
            int t = i * (steps - 1) / xDivs;
            int x = marginLeft + t * plotWidth / (steps - 1);
            g2.drawLine(x, height - marginBottom, x, height - marginBottom + 5);
            g2.drawString(String.valueOf(t), x - 5, height - marginBottom + 20);
        }

        // ticks on the Y axis
        int yDivs = 10;
        for (int i = 0; i <= yDivs; i++) {
            int yVal = i * maxVal / yDivs;
            int y = height - marginBottom - yVal * plotHeight / maxVal;
            g2.drawLine(marginLeft - 5, y, marginLeft, y);
            g2.drawString(String.valueOf(yVal), 5, y + 5);
        }

        // drawing the S/I/R lines
        for (int t = 1; t < steps; t++) {
            int x1 = marginLeft + (t - 1) * plotWidth / (steps - 1);
            int x2 = marginLeft + t * plotWidth / (steps - 1);

            // S — blue
            g2.setColor(new Color(135, 206, 250));
            int y1s = height - marginBottom - sData.get(t - 1) * plotHeight / maxVal;
            int y2s = height - marginBottom - sData.get(t) * plotHeight / maxVal;
            g2.drawLine(x1, y1s, x2, y2s);

            // I — red
            g2.setColor(new Color(255, 127, 127));
            int y1i = height - marginBottom - iData.get(t - 1) * plotHeight / maxVal;
            int y2i = height - marginBottom - iData.get(t) * plotHeight / maxVal;
            g2.drawLine(x1, y1i, x2, y2i);

            // R — green
            g2.setColor(new Color(144, 238, 144));
            int y1r = height - marginBottom - rData.get(t - 1) * plotHeight / maxVal;
            int y2r = height - marginBottom - rData.get(t) * plotHeight / maxVal;
            g2.drawLine(x1, y1r, x2, y2r);
        }

        // legend in the top-right corner
        int lx = width - marginRight + 10;
        int ly = marginTop;
        int rectSize = 12;

        g2.setColor(new Color(135, 206, 250));
        g2.fillRect(lx, ly, rectSize, rectSize);
        g2.setColor(Color.BLACK);
        g2.drawString("S (Susceptible)", lx + 15, ly + 10);

        g2.setColor(new Color(255, 127, 127));
        g2.fillRect(lx, ly + 20, rectSize, rectSize);
        g2.setColor(Color.BLACK);
        g2.drawString("I (Infected)", lx + 15, ly + 30);

        g2.setColor(new Color(144, 238, 144));
        g2.fillRect(lx, ly + 40, rectSize, rectSize);
        g2.setColor(Color.BLACK);
        g2.drawString("R (Recovered)", lx + 15, ly + 50);
    }
}
