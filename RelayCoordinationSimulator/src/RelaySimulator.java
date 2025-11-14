import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RelaySimulator extends JFrame implements ActionListener {

    private JTextField ip1Field, tds1Field, ip2Field, tds2Field, faultField;
    private JTextArea resultArea;
    private JPanel chartPanel;

    public RelaySimulator() {
        setTitle("Relay Coordination and TCC Simulator");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // === Input Section ===
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));

        inputPanel.add(new JLabel("Relay 1 Pickup Current (A):"));
        ip1Field = new JTextField(); inputPanel.add(ip1Field);

        inputPanel.add(new JLabel("Relay 1 Time Dial Setting (TDS):"));
        tds1Field = new JTextField(); inputPanel.add(tds1Field);

        inputPanel.add(new JLabel("Relay 2 Pickup Current (A):"));
        ip2Field = new JTextField(); inputPanel.add(ip2Field);

        inputPanel.add(new JLabel("Relay 2 Time Dial Setting (TDS):"));
        tds2Field = new JTextField(); inputPanel.add(tds2Field);

        inputPanel.add(new JLabel("Fault Current (A):"));
        faultField = new JTextField(); inputPanel.add(faultField);

        JButton calcButton = new JButton("Calculate & Show Graph");
        calcButton.addActionListener(this);
        inputPanel.add(calcButton);

        add(inputPanel, BorderLayout.NORTH);

        // === Result Section ===
        resultArea = new JTextArea(5, 20);
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // === Chart Section ===
        chartPanel = new JPanel();
        chartPanel.setPreferredSize(new Dimension(700, 300));
        add(chartPanel, BorderLayout.SOUTH);
    }

    private double calculateTime(double I, double Ip, double k, double alpha, double TDS) {
        return TDS * k / (Math.pow((I / Ip) - 1, alpha));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            double Ip1 = Double.parseDouble(ip1Field.getText());
            double TDS1 = Double.parseDouble(tds1Field.getText());
            double Ip2 = Double.parseDouble(ip2Field.getText());
            double TDS2 = Double.parseDouble(tds2Field.getText());
            double Ifault = Double.parseDouble(faultField.getText());

            double k = 0.14, alpha = 0.02;

            double time1 = calculateTime(Ifault, Ip1, k, alpha, TDS1);
            double time2 = calculateTime(Ifault, Ip2, k, alpha, TDS2);

            String coordination = (time1 > time2)
                    ? "✅ Coordination OK (Relay 2 operates first)"
                    : "⚠️ Coordination NOT OK (Relay 1 operates first)";

            resultArea.setText(String.format(
                    "Relay 1 Operating Time: %.3f s\nRelay 2 Operating Time: %.3f s\n\n%s",
                    time1, time2, coordination));

            showChart(Ip1, TDS1, Ip2, TDS2);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showChart(double Ip1, double TDS1, double Ip2, double TDS2) {
        XYSeries r1 = new XYSeries("Relay 1");
        XYSeries r2 = new XYSeries("Relay 2");
        double k = 0.14, alpha = 0.02;

        for (double I = Math.min(Ip1, Ip2) * 1.1; I <= Math.max(Ip1, Ip2) * 10; I += 0.1 * Math.min(Ip1, Ip2)) {
            r1.add(I, calculateTime(I, Ip1, k, alpha, TDS1));
            r2.add(I, calculateTime(I, Ip2, k, alpha, TDS2));
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(r1);
        dataset.addSeries(r2);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Time-Current Characteristic (TCC) Curve",
                "Fault Current (A)",
                "Operating Time (s)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chartPanel.removeAll();
        chartPanel.setLayout(new BorderLayout());
        chartPanel.add(new ChartPanel(chart), BorderLayout.CENTER);
        chartPanel.validate();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RelaySimulator app = new RelaySimulator();
            app.setVisible(true);
        });
    }
}
