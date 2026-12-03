package hospitalsystem;

import java.awt.*;
import javax.swing.*;

public class HospitalGraphicsPanel extends JPanel {
    private int pulseX = 375;
    private int beatSize = 0;
    private boolean running = true;
    private PulseThread pulseThread;

    public HospitalGraphicsPanel() {
        setBackground(new Color(242, 248, 252));
        pulseThread = new PulseThread();
        pulseThread.start();
    }

    public void stopAnimation() {
        running = false;
        if (pulseThread != null) {
            pulseThread.interrupt();
        }
    }

    private class PulseThread extends Thread {
        @Override
        public void run() {
            while (running) {
                pulseX += 3;
                if (pulseX > 705) {
                    pulseX = 375;
                }

                if (pulseX >= 492 && pulseX <= 532) {
                    beatSize = 5;
                } else {
                    beatSize = 0;
                }

                repaint();
                try {
                    Thread.sleep(25);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private int getEcgY(int x) {
        int baseY = 230;
        if (x < 445) return baseY;
        if (x < 458) return baseY - (x - 445);
        if (x < 471) return (baseY - 13) + (x - 458);
        if (x < 485) return baseY;
        if (x < 495) return baseY + (x - 485) * 2;
        if (x < 512) return (baseY + 20) - (x - 495) * 6;
        if (x < 528) return (baseY - 82) + (x - 512) * 8;
        if (x < 540) return (baseY + 46) - (x - 528) * 4;
        if (x < 562) return baseY;
        if (x < 580) return baseY - (x - 562);
        if (x < 598) return (baseY - 18) + (x - 580);
        return baseY;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);
        g.fillRoundRect(45, 20, 695, 385, 24, 24);
        g.setColor(new Color(185, 212, 228));
        g.drawRoundRect(45, 20, 695, 385, 24, 24);

        g.setColor(new Color(233, 243, 250));
        for (int gx = 70; gx < 725; gx += 25) {
            g.drawLine(gx, 35, gx, 390);
        }
        for (int gy = 40; gy < 390; gy += 25) {
            g.drawLine(60, gy, 725, gy);
        }

        g.setColor(new Color(0, 105, 130));
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("City Care General Hospital", 230, 72);

        g.setColor(new Color(210, 232, 242));
        g.drawLine(90, 92, 695, 92);

        int cx = 152;
        int cy = 228;

        g.setColor(new Color(255, 230, 235));
        g.fillOval(cx - 60 - beatSize, cy - 55 - beatSize, 120 + beatSize * 2, 118 + beatSize * 2);

        g.setColor(new Color(220, 45, 65));
        g.fillOval(cx - 42 - beatSize, cy - 32 - beatSize, 46 + beatSize, 46 + beatSize);
        g.fillOval(cx - 4, cy - 32 - beatSize, 46 + beatSize, 46 + beatSize);

        int[] xPoints = {cx - 41 - beatSize, cx + 41 + beatSize, cx};
        int[] yPoints = {cy - 2, cy - 2, cy + 48 + beatSize};
        g.fillPolygon(xPoints, yPoints, 3);

        g.setColor(new Color(0, 115, 135));
        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        g.drawString("72 BPM", 235, 222);

        g.setColor(new Color(16, 150, 95));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("PULSE: ACTIVE", 237, 248);

        g.setColor(new Color(200, 224, 236));
        g.drawLine(360, 130, 360, 330);

        g.setColor(new Color(16, 165, 110));
        for (int x = 375; x < 705; x++) {
            int y1 = getEcgY(x);
            int y2 = getEcgY(x + 1);
            g.drawLine(x, y1, x + 1, y2);
            g.drawLine(x, y1 + 1, x + 1, y2 + 1);
        }

        int dotY = getEcgY(pulseX);
        g.setColor(new Color(255, 215, 220));
        g.fillOval(pulseX - 10, dotY - 10, 20, 20);
        g.setColor(new Color(220, 45, 65));
        g.fillOval(pulseX - 6, dotY - 6, 12, 12);

        g.setColor(new Color(110, 140, 160));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("10-Table Relational Hospital Database Ready", 268, 372);
    }
}
