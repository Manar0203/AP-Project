package hospitalsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class MainHospitalFrame extends JFrame implements Runnable {
    private JMenuItem departmentsItem;
    private JMenuItem roomsItem;
    private JMenuItem usersItem;
    private JMenuItem logoutItem;
    private JMenuItem exitItem;

    private JMenuItem doctorsItem;
    private JMenuItem nursesItem;

    private JMenuItem patientsItem;
    private JMenuItem appointmentsItem;

    private JMenuItem medicationsItem;
    private JMenuItem prescriptionsItem;
    private JMenuItem billsItem;

    private JMenuItem aboutItem;

    private JLabel clockLabel;
    private Thread clockThread;
    private boolean running = true;
    private HospitalGraphicsPanel graphicsPanel;

    public MainHospitalFrame(String loggedUser, String role) {
        super("Hospital Management System - Main Interface");
        setLayout(new BorderLayout());

        JMenu hospitalMenu = new JMenu("Hospital");
        hospitalMenu.setMnemonic('H');

        JMenu staffMenu = new JMenu("Medical Staff");
        staffMenu.setMnemonic('M');

        JMenu patientMenu = new JMenu("Patients & Visits");
        patientMenu.setMnemonic('P');

        JMenu pharmacyMenu = new JMenu("Pharmacy & Billing");
        pharmacyMenu.setMnemonic('B');

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('E');

        departmentsItem = new JMenuItem("Manage Departments");
        departmentsItem.setMnemonic('D');

        roomsItem = new JMenuItem("Manage Rooms");
        roomsItem.setMnemonic('R');

        usersItem = new JMenuItem("Manage System Users");
        usersItem.setMnemonic('U');

        logoutItem = new JMenuItem("Logout");
        logoutItem.setMnemonic('L');

        exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic('X');

        doctorsItem = new JMenuItem("Manage Doctors");
        doctorsItem.setMnemonic('O');

        nursesItem = new JMenuItem("Manage Nurses");
        nursesItem.setMnemonic('N');

        patientsItem = new JMenuItem("Manage Patients");
        patientsItem.setMnemonic('T');

        appointmentsItem = new JMenuItem("Manage Appointments");
        appointmentsItem.setMnemonic('A');

        medicationsItem = new JMenuItem("Manage Medications");
        medicationsItem.setMnemonic('C');

        prescriptionsItem = new JMenuItem("Manage Prescriptions");
        prescriptionsItem.setMnemonic('S');

        billsItem = new JMenuItem("Manage Bills");
        billsItem.setMnemonic('I');

        aboutItem = new JMenuItem("About System");
        aboutItem.setMnemonic('Y');

        hospitalMenu.add(departmentsItem);
        hospitalMenu.add(roomsItem);
        hospitalMenu.add(usersItem);
        hospitalMenu.addSeparator();
        hospitalMenu.add(logoutItem);
        hospitalMenu.add(exitItem);

        staffMenu.add(doctorsItem);
        staffMenu.add(nursesItem);

        patientMenu.add(patientsItem);
        patientMenu.add(appointmentsItem);

        pharmacyMenu.add(medicationsItem);
        pharmacyMenu.add(prescriptionsItem);
        pharmacyMenu.add(billsItem);

        helpMenu.add(aboutItem);

        JMenuBar bar = new JMenuBar();
        bar.add(hospitalMenu);
        bar.add(staffMenu);
        bar.add(patientMenu);
        bar.add(pharmacyMenu);
        bar.add(helpMenu);
        setJMenuBar(bar);

        ItemHandler handler = new ItemHandler();
        departmentsItem.addActionListener(handler);
        roomsItem.addActionListener(handler);
        usersItem.addActionListener(handler);
        logoutItem.addActionListener(handler);
        exitItem.addActionListener(handler);
        doctorsItem.addActionListener(handler);
        nursesItem.addActionListener(handler);
        patientsItem.addActionListener(handler);
        appointmentsItem.addActionListener(handler);
        medicationsItem.addActionListener(handler);
        prescriptionsItem.addActionListener(handler);
        billsItem.addActionListener(handler);
        aboutItem.addActionListener(handler);

        graphicsPanel = new HospitalGraphicsPanel();
        add(graphicsPanel, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(0, 105, 130));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));

        JLabel userStatusLabel = new JLabel("Logged in as: " + loggedUser + " (" + role + ")");
        userStatusLabel.setForeground(Color.WHITE);
        userStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        clockLabel = new JLabel("Hospital Clock: --:--:--", SwingConstants.RIGHT);
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setFont(new Font("Monospaced", Font.BOLD, 14));

        statusPanel.add(userStatusLabel, BorderLayout.WEST);
        statusPanel.add(clockLabel, BorderLayout.EAST);
        add(statusPanel, BorderLayout.SOUTH);

        clockThread = new Thread(this);
        clockThread.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopThreads();
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 530);
        setLocationRelativeTo(null);
    }

    private void stopThreads() {
        running = false;
        if (clockThread != null) {
            clockThread.interrupt();
        }
        if (graphicsPanel != null) {
            graphicsPanel.stopAnimation();
        }
    }

    @Override
    public void run() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        while (running) {
            String currentTime = formatter.format(new Date());
            clockLabel.setText("Hospital Clock: " + currentTime);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private class ItemHandler implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == departmentsItem) {
                new TableManagerFrame("Hospital Departments", "departments",
                        new String[]{"Department ID:", "Department Name:", "Floor No:", "Phone:"}).setVisible(true);
            } else if (e.getSource() == roomsItem) {
                new TableManagerFrame("Hospital Rooms", "rooms",
                        new String[]{"Room ID:", "Room Number:", "Room Type:", "Status:", "Department ID (FK):"}).setVisible(true);
            } else if (e.getSource() == usersItem) {
                new TableManagerFrame("System Users", "users",
                        new String[]{"User ID:", "Username:", "Password:", "Role:"}).setVisible(true);
            } else if (e.getSource() == doctorsItem) {
                new TableManagerFrame("Hospital Doctors", "doctors",
                        new String[]{"Doctor ID:", "Doctor Name:", "Specialty:", "Phone:", "Department ID (FK):"}).setVisible(true);
            } else if (e.getSource() == nursesItem) {
                new TableManagerFrame("Hospital Nurses", "nurses",
                        new String[]{"Nurse ID:", "Nurse Name:", "Shift:", "Phone:", "Department ID (FK):"}).setVisible(true);
            } else if (e.getSource() == patientsItem) {
                new TableManagerFrame("Hospital Patients", "patients",
                        new String[]{"Patient ID:", "Patient Name:", "Age:", "Gender:", "Phone:"}).setVisible(true);
            } else if (e.getSource() == appointmentsItem) {
                new TableManagerFrame("Patient Appointments", "appointments",
                        new String[]{"Appointment ID:", "Patient ID (FK):", "Doctor ID (FK):", "Date (YYYY-MM-DD):", "Status:"}).setVisible(true);
            } else if (e.getSource() == medicationsItem) {
                new TableManagerFrame("Hospital Medications", "medications",
                        new String[]{"Medication ID:", "Medication Name:", "Dosage:", "Stock Quantity:", "Unit Price:"}).setVisible(true);
            } else if (e.getSource() == prescriptionsItem) {
                new TableManagerFrame("Patient Prescriptions", "prescriptions",
                        new String[]{"Prescription ID:", "Patient ID (FK):", "Doctor ID (FK):", "Medication ID (FK):", "Instructions:"}).setVisible(true);
            } else if (e.getSource() == billsItem) {
                new TableManagerFrame("Patient Billing", "bills",
                        new String[]{"Bill ID:", "Patient ID (FK):", "Appointment ID (FK):", "Amount:", "Payment Status:"}).setVisible(true);
            } else if (e.getSource() == aboutItem) {
                JOptionPane.showMessageDialog(MainHospitalFrame.this,
                        "Hospital Relational Database System (10 Tables)\n"
                        + "Users, Departments, Rooms, Doctors, Nurses, Patients, Appointments, Medications, Prescriptions, Bills",
                        "About System", JOptionPane.INFORMATION_MESSAGE);
            } else if (e.getSource() == logoutItem) {
                stopThreads();
                new LoginFrame().setVisible(true);
                dispose();
            } else if (e.getSource() == exitItem) {
                stopThreads();
                System.exit(0);
            }
        }
    }
}
