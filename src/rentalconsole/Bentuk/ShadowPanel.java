package rentalconsole.Bentuk;
import javax.swing.*;
import java.awt.*;

public class ShadowPanel extends JPanel {

    public ShadowPanel() {
        setOpaque(false); // supaya bayangannya transparan
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Shadow (bayangan)
        g2.setColor(new Color(0, 0, 0, 40)); // hitam transparan
        g2.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 25, 25);

        super.paintComponent(g);
    }
}

