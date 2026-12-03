package hospitalsystem;

public class HospitalSystem {
    public static void main(String[] args) {
        DatabaseSetup.initialize();
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
    }
}
