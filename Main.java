import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

public class Main extends JFrame {

    // --- SSH Connection Details (Docker Lab) ---
    private static final String SSH_USER = "ipv4-host";
    private static final String SSH_PASSWORD = "host@ipv4"; 
    private static final String GATEWAY_IP = "127.0.0.1"; 
    private static final int SSH_PORT = 2222;

    // --- GUI Components ---
    private JTextArea consoleOutput;
    private JTextArea resultTableArea; 
    private JRadioButton rbDualStack, rbTunneling, rbNAT64;
    private JButton btnRunTest;
    private JButton btnConfig;
    private JLabel statusLabel;

    // --- Data Storage ---
    private final Map<String, String> resultsMap = new HashMap<>();

    public Main() {
        super("IPv6 Migration Control Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLayout(new BorderLayout(10, 10));

        // --- 1. Top Panel: Strategy Selection ---
        JPanel topPanel = createStrategyPanel();
        add(topPanel, BorderLayout.NORTH);

        // --- 2. Center Panel: Console & Results ---
        JSplitPane centerSplit = createCenterPanel();
        add(centerSplit, BorderLayout.CENTER);

        // --- 3. Bottom Panel: Status Bar ---
        statusLabel = new JLabel(" Status: Ready. Docker Environment Detected.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(statusLabel, BorderLayout.SOUTH);

        // Initialize empty result map entries
        resultsMap.put("DUAL_V4_RTT_RAW", "N/A"); 
        resultsMap.put("DUAL_THROUGHPUT", "N/A");
        resultsMap.put("TUNNEL_RTT", "N/A");
        resultsMap.put("TUNNEL_THROUGHPUT", "N/A");
        resultsMap.put("NAT64_RTT", "N/A");
        resultsMap.put("NAT64_THROUGHPUT", "N/A");
        
        updateResultTable(); 

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel.");
        }
        setVisible(true);
    }

    private JPanel createStrategyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Migration Strategy Control"));

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        ButtonGroup group = new ButtonGroup();

        rbDualStack = new JRadioButton("Dual-Stack (Baseline)");
        rbTunneling = new JRadioButton("Tunneling (6to4)");
        rbNAT64 = new JRadioButton("NAT64 (Kernel)");

        group.add(rbDualStack);
        group.add(rbTunneling);
        group.add(rbNAT64);

        radioPanel.add(rbDualStack);
        radioPanel.add(rbTunneling);
        radioPanel.add(rbNAT64);
        rbDualStack.setSelected(true); 

        panel.add(radioPanel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnConfig = new JButton("Configure Network");
        btnRunTest = new JButton("Run Performance Test");

        btnConfig.addActionListener(this::handleConfigureClick);
        btnRunTest.addActionListener(this::handleTestClick);

        buttonPanel.add(btnConfig);
        buttonPanel.add(btnRunTest);

        panel.add(buttonPanel, BorderLayout.EAST);
        return panel;
    }

    private JSplitPane createCenterPanel() {
        // Console Output
        consoleOutput = new JTextArea("Console Output:\n", 20, 60);
        consoleOutput.setEditable(false);
        JScrollPane consoleScroll = new JScrollPane(consoleOutput);
        consoleScroll.setBorder(BorderFactory.createTitledBorder("Live Command Output"));
        
        // Result Table Area (for comparison)
        resultTableArea = new JTextArea();
        resultTableArea.setEditable(false);
        resultTableArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JScrollPane resultScroll = new JScrollPane(resultTableArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Performance Comparison (RTT & Throughput)"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, consoleScroll, resultScroll);
        splitPane.setResizeWeight(0.6); 
        return splitPane;
    }

    private void updateResultTable() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-18s | %-15s | %-15s\n", "STRATEGY", "AVG RTT (ms)", "THROUGHPUT (Gbps)"));
        sb.append("----------------------------------------------------------\n");
        
        sb.append(String.format("%-18s | %-15s | %-15s\n", "Dual-Stack", cleanRtt(resultsMap.get("DUAL_V4_RTT")), resultsMap.get("DUAL_THROUGHPUT")));
        sb.append(String.format("%-18s | %-15s | %-15s\n", "Tunneling (6to4)", cleanRtt(resultsMap.get("TUNNEL_RTT")), resultsMap.get("TUNNEL_THROUGHPUT")));
        sb.append(String.format("%-18s | %-15s | %-15s\n", "Kernel NAT64", cleanRtt(resultsMap.get("NAT64_RTT")), resultsMap.get("NAT64_THROUGHPUT")));

        resultTableArea.setText(sb.toString());
    }
    
    private String cleanRtt(String rtt) {
        if (rtt == null || rtt.equals("N/A")) return "N/A";
        try { return String.format("%.3f", Double.parseDouble(rtt)); } catch (NumberFormatException e) { return rtt; }
    }

    // --- Action Handlers ---

    private String getStrategyBaseName() {
        String strategy = getSelectedStrategy();
        String baseName = strategy.toLowerCase().replace("-", "_");
        if (baseName.contains("nat64")) { return "kernel_nat64"; }
        return baseName;
    }

    private void handleConfigureClick(ActionEvent e) {
        String baseName = getStrategyBaseName();
        String scriptPath = "/home/ipv4-host/config_" + baseName + ".sh";
        String command = "sudo " + scriptPath; 
        executeCommandAsync(command, "Configuring network for " + getSelectedStrategy() + "...");
    }

    private void handleTestClick(ActionEvent e) {
        String baseName = getStrategyBaseName();
        String scriptPath = "/home/ipv4-host/run_test_" + baseName + ".sh";
        String command = "sudo " + scriptPath; 
        executeCommandAsync(command, "Running performance test for " + getSelectedStrategy() + "...");
    }

    private String getSelectedStrategy() {
        if (rbDualStack.isSelected()) return "Dual-Stack";
        if (rbTunneling.isSelected()) return "Tunneling";
        if (rbNAT64.isSelected()) return "Kernel NAT64";
        return "None";
    }

    private void executeCommandAsync(String command, String startMessage) {
        consoleOutput.append(startMessage + "\n");
        statusLabel.setText(" Status: Executing command...");
        btnConfig.setEnabled(false);
        btnRunTest.setEnabled(false);
        
        String prefix = getStrategyBaseName().toUpperCase().split("_")[0];

        new Thread(() -> {
            String result = executeSshCommand(command, prefix);
            SwingUtilities.invokeLater(() -> {
                consoleOutput.append("\n--- Command Output ---\n" + result + "\n----------------------\n");
                statusLabel.setText(" Status: Command finished.");
                if (command.contains("run_test")) { updateResultTable(); }
                btnConfig.setEnabled(true);
                btnRunTest.setEnabled(true);
            });
        }).start();
    }
    
    // --- UPDATED SSH METHOD WITH GBPS CONVERSION ---
    private String executeSshCommand(String command, String dataPrefix) {
        Session session = null;
        ChannelExec channel = null;
        StringBuilder output = new StringBuilder();
        Map<String, String> rawMetricBlocks = new HashMap<>();
        String currentMetricKey = null;

        try {
            JSch jsch = new JSch();
            session = jsch.getSession(SSH_USER, GATEWAY_IP, SSH_PORT);
            session.setPassword(SSH_PASSWORD);
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();

            channel = (ChannelExec) session.openChannel("exec");
            channel.setPty(true); // Fix for Sudo
            channel.setCommand(command + " 2>&1"); // Redirect errors
            
            channel.setInputStream(null);
            InputStream stdout = channel.getInputStream();
            channel.connect();

            BufferedReader reader = new BufferedReader(new InputStreamReader(stdout));
            String line;
            
            while ((line = reader.readLine()) != null) {
                if (!line.contains("Welcome to Ubuntu") && !line.contains("Last login")) {
                    output.append(line).append("\n");
                }
                
                if (line.startsWith("[METRIC:")) {
                    currentMetricKey = line.split("[\\[\\]: ]+")[2].trim();
                    if (currentMetricKey.endsWith("RTT")) { rawMetricBlocks.put(currentMetricKey, ""); }
                    else if (currentMetricKey.contains("THROUGHPUT")) {
                         String valueLine = reader.readLine();
                         if (valueLine != null) {
                             output.append(valueLine).append("\n"); 
                             
                             // Regex to capture Number and Unit (M or G)
                             // Handles "42319 Mbits/sec" or "42.3 Mbits/sec"
                             Pattern thruPattern = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(G|M)bits/sec"); 
                             Matcher m = thruPattern.matcher(valueLine);
                             
                             if (m.find()) { 
                                 double val = Double.parseDouble(m.group(1));
                                 String unit = m.group(2); // G or M
                                 
                                 // Convert to Gbps
                                 if (unit.equals("M")) {
                                     val = val / 1000.0;
                                 }
                                 
                                 resultsMap.put(currentMetricKey, String.format("%.2f Gbps", val));
                             }
                         }
                         currentMetricKey = null; 
                    }
                } else if (currentMetricKey != null && currentMetricKey.endsWith("RTT") && !line.isEmpty()) {
                    rawMetricBlocks.put(currentMetricKey, rawMetricBlocks.get(currentMetricKey) + line + "\n");
                }
            }
            
            while (!channel.isClosed()) { Thread.sleep(100); }
            output.append("Exit Status: ").append(channel.getExitStatus()).append("\n");

            Pattern rttPattern = Pattern.compile("(\\d+\\.\\d+)/(\\d+\\.\\d+)/(\\d+\\.\\d+)/(\\d+\\.\\d+)\\s*ms");
            for (Map.Entry<String, String> entry : rawMetricBlocks.entrySet()) {
                if (entry.getKey().endsWith("RTT")) { 
                    Matcher m = rttPattern.matcher(entry.getValue());
                    if (m.find()) { resultsMap.put(entry.getKey(), m.group(2).trim()); }
                } 
            }

        } catch (Exception e) {
            output.append("SSH Error: ").append(e.getMessage()).append("\n");
            e.printStackTrace();
        } finally {
            if (channel != null) channel.disconnect();
            if (session != null) session.disconnect();
        }
        return output.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}