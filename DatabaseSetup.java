package hospitalsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class DatabaseSetup {
    public static void initialize() {
        String serverUrl = "jdbc:mysql://localhost:3306/";
        String dbUrl = "jdbc:mysql://localhost:3306/hospital_db";
        String user = "root";
        String password = "";

        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DriverManager.getConnection(serverUrl, user, password);
            statement = connection.createStatement();
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS hospital_db");
            statement.close();
            connection.close();

            connection = DriverManager.getConnection(dbUrl, user, password);
            statement = connection.createStatement();

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "user_id INT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL, "
                    + "password VARCHAR(50) NOT NULL, "
                    + "role VARCHAR(30) NOT NULL)");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS departments ("
                    + "dept_id INT PRIMARY KEY, "
                    + "dept_name VARCHAR(60) NOT NULL, "
                    + "floor_no INT NOT NULL, "
                    + "phone VARCHAR(20) NOT NULL)");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS doctors ("
                    + "doctor_id INT PRIMARY KEY, "
                    + "doctor_name VARCHAR(60) NOT NULL, "
                    + "specialty VARCHAR(60) NOT NULL, "
                    + "phone VARCHAR(20) NOT NULL, "
                    + "dept_id INT NOT NULL, "
                    + "FOREIGN KEY (dept_id) REFERENCES departments(dept_id))");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS nurses ("
                    + "nurse_id INT PRIMARY KEY, "
                    + "nurse_name VARCHAR(60) NOT NULL, "
                    + "shift VARCHAR(30) NOT NULL, "
                    + "phone VARCHAR(20) NOT NULL, "
                    + "dept_id INT NOT NULL, "
                    + "FOREIGN KEY (dept_id) REFERENCES departments(dept_id))");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS rooms ("
                    + "room_id INT PRIMARY KEY, "
                    + "room_number VARCHAR(20) NOT NULL, "
                    + "room_type VARCHAR(30) NOT NULL, "
                    + "status VARCHAR(30) NOT NULL, "
                    + "dept_id INT NOT NULL, "
                    + "FOREIGN KEY (dept_id) REFERENCES departments(dept_id))");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS patients ("
                    + "patient_id INT PRIMARY KEY, "
                    + "patient_name VARCHAR(60) NOT NULL, "
                    + "age INT NOT NULL, "
                    + "gender VARCHAR(15) NOT NULL, "
                    + "phone VARCHAR(20) NOT NULL)");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS appointments ("
                    + "appointment_id INT PRIMARY KEY, "
                    + "patient_id INT NOT NULL, "
                    + "doctor_id INT NOT NULL, "
                    + "app_date VARCHAR(20) NOT NULL, "
                    + "status VARCHAR(30) NOT NULL, "
                    + "FOREIGN KEY (patient_id) REFERENCES patients(patient_id), "
                    + "FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id))");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS medications ("
                    + "med_id INT PRIMARY KEY, "
                    + "med_name VARCHAR(60) NOT NULL, "
                    + "dosage VARCHAR(30) NOT NULL, "
                    + "stock_qty INT NOT NULL, "
                    + "unit_price DOUBLE NOT NULL)");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS prescriptions ("
                    + "prescription_id INT PRIMARY KEY, "
                    + "patient_id INT NOT NULL, "
                    + "doctor_id INT NOT NULL, "
                    + "med_id INT NOT NULL, "
                    + "instructions VARCHAR(80) NOT NULL, "
                    + "FOREIGN KEY (patient_id) REFERENCES patients(patient_id), "
                    + "FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id), "
                    + "FOREIGN KEY (med_id) REFERENCES medications(med_id))");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS bills ("
                    + "bill_id INT PRIMARY KEY, "
                    + "patient_id INT NOT NULL, "
                    + "appointment_id INT NOT NULL, "
                    + "amount DOUBLE NOT NULL, "
                    + "payment_status VARCHAR(30) NOT NULL, "
                    + "FOREIGN KEY (patient_id) REFERENCES patients(patient_id), "
                    + "FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id))");

            resultSet = statement.executeQuery("SELECT COUNT(*) FROM users");
            if (resultSet.next() && resultSet.getInt(1) == 0) {
                statement.executeUpdate("INSERT INTO users VALUES (1, 'admin', '1234', 'Administrator')");
                statement.executeUpdate("INSERT INTO users VALUES (2, 'doctor', '1111', 'Doctor')");
                statement.executeUpdate("INSERT INTO users VALUES (3, 'nurse', '2222', 'Nurse')");

                statement.executeUpdate("INSERT INTO departments VALUES (1, 'Cardiology', 2, '011-4501001')");
                statement.executeUpdate("INSERT INTO departments VALUES (2, 'Pediatrics', 1, '011-4501002')");
                statement.executeUpdate("INSERT INTO departments VALUES (3, 'Neurology', 3, '011-4501003')");
                statement.executeUpdate("INSERT INTO departments VALUES (4, 'Emergency', 1, '011-4501004')");

                statement.executeUpdate("INSERT INTO doctors VALUES (101, 'Dr. Ahmed Hassan', 'Cardiologist', '0501112233', 1)");
                statement.executeUpdate("INSERT INTO doctors VALUES (102, 'Dr. Sara Ali', 'Pediatrician', '0502223344', 2)");
                statement.executeUpdate("INSERT INTO doctors VALUES (103, 'Dr. Omar Khalid', 'Neurologist', '0503334455', 3)");
                statement.executeUpdate("INSERT INTO doctors VALUES (104, 'Dr. Mona Tariq', 'Emergency Specialist', '0504445566', 4)");

                statement.executeUpdate("INSERT INTO patients VALUES (201, 'Noor Ibrahim', 28, 'Female', '0551112233')");
                statement.executeUpdate("INSERT INTO patients VALUES (202, 'Yousef Adel', 9, 'Male', '0552223344')");
                statement.executeUpdate("INSERT INTO patients VALUES (203, 'Layla Mahmoud', 45, 'Female', '0553334455')");
                statement.executeUpdate("INSERT INTO patients VALUES (204, 'Kareem Sami', 34, 'Male', '0554445566')");

                statement.executeUpdate("INSERT INTO appointments VALUES (301, 201, 101, '2026-12-01', 'Scheduled')");
                statement.executeUpdate("INSERT INTO appointments VALUES (302, 202, 102, '2026-12-01', 'Completed')");
                statement.executeUpdate("INSERT INTO appointments VALUES (303, 203, 103, '2026-12-02', 'Scheduled')");
                statement.executeUpdate("INSERT INTO appointments VALUES (304, 204, 104, '2026-12-03', 'Pending')");

                statement.executeUpdate("INSERT INTO bills VALUES (401, 201, 301, 350.0, 'Unpaid')");
                statement.executeUpdate("INSERT INTO bills VALUES (402, 202, 302, 200.0, 'Paid')");
                statement.executeUpdate("INSERT INTO bills VALUES (403, 203, 303, 500.0, 'Unpaid')");
                statement.executeUpdate("INSERT INTO bills VALUES (404, 204, 304, 450.0, 'Pending')");
            }
            resultSet.close();

            resultSet = statement.executeQuery("SELECT COUNT(*) FROM nurses");
            if (resultSet.next() && resultSet.getInt(1) == 0) {
                statement.executeUpdate("INSERT INTO nurses VALUES (151, 'Huda Mansour', 'Morning', '0506661122', 1)");
                statement.executeUpdate("INSERT INTO nurses VALUES (152, 'Reem Saleh', 'Evening', '0506662233', 2)");
                statement.executeUpdate("INSERT INTO nurses VALUES (153, 'Tariq Nasser', 'Night', '0506663344', 3)");
                statement.executeUpdate("INSERT INTO nurses VALUES (154, 'Lina Majed', 'Morning', '0506664455', 4)");

                statement.executeUpdate("INSERT INTO rooms VALUES (501, 'C-201', 'ICU', 'Occupied', 1)");
                statement.executeUpdate("INSERT INTO rooms VALUES (502, 'P-104', 'Ward', 'Available', 2)");
                statement.executeUpdate("INSERT INTO rooms VALUES (503, 'N-302', 'Private', 'Occupied', 3)");
                statement.executeUpdate("INSERT INTO rooms VALUES (504, 'E-101', 'Emergency Bay', 'Available', 4)");

                statement.executeUpdate("INSERT INTO medications VALUES (601, 'Amoxicillin', '500 mg', 120, 25.0)");
                statement.executeUpdate("INSERT INTO medications VALUES (602, 'Paracetamol', '650 mg', 250, 12.0)");
                statement.executeUpdate("INSERT INTO medications VALUES (603, 'Atorvastatin', '20 mg', 90, 45.0)");
                statement.executeUpdate("INSERT INTO medications VALUES (604, 'Ibuprofen', '400 mg', 180, 18.0)");

                statement.executeUpdate("INSERT INTO prescriptions VALUES (701, 201, 101, 603, '1 tablet daily after dinner')");
                statement.executeUpdate("INSERT INTO prescriptions VALUES (702, 202, 102, 601, '1 capsule twice daily for 7 days')");
                statement.executeUpdate("INSERT INTO prescriptions VALUES (703, 203, 103, 602, '1 tablet every 8 hours as needed')");
                statement.executeUpdate("INSERT INTO prescriptions VALUES (704, 204, 104, 604, '1 tablet after meals for 5 days')");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Database Error: " + ex.getMessage());
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
