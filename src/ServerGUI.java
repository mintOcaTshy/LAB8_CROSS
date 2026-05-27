import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ServerGUI extends JFrame {
    private JTextField textFieldPort;
    private JTextArea textArea;
    private JButton btnStart, btnStop, btnSave, btnLoad, btnExit;

    private Registry registry;
    private ConferenceServiceImpl service;
    private boolean isRunning = false;

    public ServerGUI() {
        setTitle("Сервер конференції");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Порт RMI:"));
        textFieldPort = new JTextField("1099", 5);
        topPanel.add(textFieldPort);

        btnStart = new JButton("Start RMI");
        btnStop = new JButton("Stop RMI");
        btnStop.setEnabled(false);
        topPanel.add(btnStart);
        topPanel.add(btnStop);

        add(topPanel, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setEditable(false);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        btnSave = new JButton("Save XML");
        btnLoad = new JButton("Load XML");
        btnExit = new JButton("Exit");

        bottomPanel.add(btnSave);
        bottomPanel.add(btnLoad);
        bottomPanel.add(btnExit);
        add(bottomPanel, BorderLayout.SOUTH);

        setupActions();
    }

    private void setupActions() {
        btnStart.addActionListener(e -> {
            try {
                int port = Integer.parseInt(textFieldPort.getText());
                service = new ConferenceServiceImpl();
                registry = LocateRegistry.createRegistry(port);
                registry.rebind("ConferenceService", service);
                isRunning = true;
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
                textFieldPort.setEnabled(false);
                log("Сервер RMI запущено на порту " + port);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка запуску: " + ex.getMessage());
            }
        });

        btnStop.addActionListener(e -> {
            try {
                registry.unbind("ConferenceService");
                UnicastRemoteObject.unexportObject(registry, true);
                isRunning = false;
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
                textFieldPort.setEnabled(true);
                log("Сервер RMI зупинено.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка зупинки: " + ex.getMessage());
            }
        });

        btnSave.addActionListener(e -> {
            if (service == null || service.getConfereesList().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Немає даних для збереження");
                return;
            }
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    XMLUtility.saveToFile(service.getConfereesList(), file);
                    log("Дані збережено у файл: " + file.getAbsolutePath());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Помилка збереження: " + ex.getMessage());
                }
            }
        });

        btnLoad.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    List<Conferee> list = XMLUtility.loadFromFile(file);
                    if (service == null) {
                        service = new ConferenceServiceImpl();
                    }
                    service.setConfereesList(list);
                    log("Дані завантажено. Кількість учасників: " + list.size());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Помилка завантаження: " + ex.getMessage());
                }
            }
        });

        btnExit.addActionListener(e -> System.exit(0));
    }

    private void log(String msg) {
        textArea.append(msg + "\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerGUI().setVisible(true));
    }
}