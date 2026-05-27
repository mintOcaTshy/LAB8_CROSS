import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientGUI extends JFrame {
    private JTextField txtName, txtFamilyName, txtWork, txtReport, txtEmail;
    private JButton btnRegister, btnGetAll, btnClear, btnFinish;

    public ClientGUI() {
        setTitle("Реєстрація на конференцію");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Ім'я:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Прізвище:"));
        txtFamilyName = new JTextField();
        formPanel.add(txtFamilyName);

        formPanel.add(new JLabel("Місце роботи:"));
        txtWork = new JTextField();
        formPanel.add(txtWork);

        formPanel.add(new JLabel("Назва доповіді:"));
        txtReport = new JTextField();
        formPanel.add(txtReport);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnRegister = new JButton("Register");
        btnGetAll = new JButton("Get All");
        btnClear = new JButton("Clear");
        btnFinish = new JButton("Finish");

        btnPanel.add(btnRegister);
        btnPanel.add(btnGetAll);
        btnPanel.add(btnClear);
        btnPanel.add(btnFinish);

        add(btnPanel, BorderLayout.SOUTH);

        setupActions();
    }

    private void setupActions() {
        btnClear.addActionListener(e -> {
            txtName.setText("");
            txtFamilyName.setText("");
            txtWork.setText("");
            txtReport.setText("");
            txtEmail.setText("");
        });

        btnFinish.addActionListener(e -> System.exit(0));

        btnRegister.addActionListener(e -> {
            try {
                Registry registry = LocateRegistry.getRegistry("localhost", 1099);
                ConferenceService service = (ConferenceService) registry.lookup("ConferenceService");

                Conferee c = new Conferee(
                        txtName.getText(),
                        txtFamilyName.getText(),
                        txtWork.getText(),
                        txtReport.getText(),
                        txtEmail.getText()
                );

                service.registerConferee(c);
                JOptionPane.showMessageDialog(this, "Учасника успішно зареєстровано", "Успіх", JOptionPane.INFORMATION_MESSAGE);
                btnClear.doClick();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка з'єднання: " + ex.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnGetAll.addActionListener(e -> {
            try {
                Registry registry = LocateRegistry.getRegistry("localhost", 1099);
                ConferenceService service = (ConferenceService) registry.lookup("ConferenceService");

                String xmlData = service.getAllConfereesXML();

                JTextArea ta = new JTextArea(20, 40);
                ta.setText(xmlData);
                ta.setEditable(false);
                JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Список учасників", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка з'єднання: " + ex.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientGUI().setVisible(true));
    }
}