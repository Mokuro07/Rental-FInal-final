package rentalconsole.Bentuk;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

public class RoundedButton extends JButton {

    private int radius = 20;      // tingkat kelengkungan
    private Color backgroundColor = new Color(0, 120, 215);
    private Color hoverColor = new Color(0, 150, 255);
    private Color pressedColor = new Color(0, 90, 180);

    private boolean hover;
    private boolean pressed;

    public RoundedButton() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);

        // mouse event untuk efek hover dan press
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                hover = false;
                repaint();
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        repaint();
    }

    public void setHoverColor(Color color) {
        this.hoverColor = color;
        repaint();
    }

    public void setPressedColor(Color color) {
        this.pressedColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color drawColor;
        if (pressed) {
            drawColor = pressedColor;
        } else if (hover) {
            drawColor = hoverColor;
        } else {
            drawColor = backgroundColor;
        }

        g2.setColor(drawColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        super.paintComponent(g);
    }
}
