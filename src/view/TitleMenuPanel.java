package view;

import model.ShooterGameModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class TitleMenuPanel extends JPanel {
    public TitleMenuPanel(Runnable onPlayGame, Runnable onOpenOptions) {
        setPreferredSize(new Dimension(ShooterGameModel.ARENA_WIDTH, ShooterGameModel.ARENA_HEIGHT + 44));
        setLayout(null);

        JButton btnPlay = createStyledButton("PLAY GAME", new Color(0, 131, 143), new Color(38, 198, 218));
        btnPlay.setBounds(ShooterGameModel.ARENA_WIDTH / 2 - 110, 325, 220, 48);
        btnPlay.addActionListener(e -> onPlayGame.run());
        add(btnPlay);

        JButton btnOptions = createStyledButton("OPTIONS", new Color(21, 101, 192), new Color(66, 165, 245));
        btnOptions.setBounds(ShooterGameModel.ARENA_WIDTH / 2 - 110, 392, 220, 48);
        btnOptions.addActionListener(e -> onOpenOptions.run());
        add(btnOptions);
    }

    private JButton createStyledButton(String text, Color baseColor, Color borderColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(baseColor);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(borderColor, 2));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        GradientPaint bg = new GradientPaint(0, 0, new Color(18, 20, 38), w, h, new Color(10, 18, 34));
        g2.setPaint(bg);
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(220, 235, 255, 160));
        for (int i = 0; i < 45; i++) {
            int sx = (i * 97) % w;
            int sy = (i * 61) % h;
            g2.fillOval(sx, sy, 2, 2);
        }

        drawPlanet(g2, 165, 430, 52, new Color(216, 67, 21), new Color(255, 138, 101));
        drawPlanet(g2, 85, 365, 28, new Color(90, 100, 120), new Color(176, 190, 197));
        drawPlanet(g2, 645, 255, 34, new Color(194, 132, 34), new Color(255, 213, 79));
        drawPlanet(g2, 725, 210, 16, new Color(123, 31, 162), new Color(206, 147, 216));
        drawPlanet(g2, 665, 435, 24, new Color(136, 14, 79), new Color(244, 143, 177));
        drawPlanet(g2, 135, 210, 18, new Color(27, 94, 88), new Color(77, 182, 172));

        RoundRectangle2D glassBox = new RoundRectangle2D.Double(w / 2.0 - 145, 295, 290, 175, 18, 18);
        g2.setColor(new Color(25, 55, 85, 115));
        g2.fill(glassBox);
        g2.setColor(new Color(77, 208, 225, 170));
        g2.setStroke(new BasicStroke(1.8f));
        g2.draw(glassBox);

        int cx = w / 2;
        int cy = 185;
        g2.setColor(new Color(21, 101, 192));
        g2.fillPolygon(new int[]{cx - 210, cx - 75, cx - 60, cx - 195}, new int[]{cy - 8, cy - 8, cy + 20, cy + 20}, 4);
        g2.fillPolygon(new int[]{cx + 210, cx + 75, cx + 60, cx + 195}, new int[]{cy - 8, cy - 8, cy + 20, cy + 20}, 4);

        g2.setColor(new Color(129, 212, 250));
        g2.fillPolygon(new int[]{cx - 185, cx - 65, cx - 55, cx - 175}, new int[]{cy + 20, cy + 20, cy + 36, cy + 36}, 4);
        g2.fillPolygon(new int[]{cx + 185, cx + 65, cx + 55, cx + 175}, new int[]{cy + 20, cy + 20, cy + 36, cy + 36}, 4);

        g2.setFont(new Font("SansSerif", Font.BOLD, 32));
        g2.setColor(new Color(255, 213, 79));
        String titleTop = "SPACE STRIKE";
        int tw1 = g2.getFontMetrics().stringWidth(titleTop);
        g2.drawString(titleTop, cx - tw1 / 2, cy - 6);

        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.setColor(Color.WHITE);
        String titleBottom = "ALIEN ATTTACK";
        int tw2 = g2.getFontMetrics().stringWidth(titleBottom);
        g2.drawString(titleBottom, cx - tw2 / 2, cy + 26);
    }

    private void drawPlanet(Graphics2D g2, int cx, int cy, int r, Color darkCol, Color lightCol) {
        RadialGradientPaint gp = new RadialGradientPaint(cx - r / 3f, cy - r / 3f, r * 1.2f,
                new float[]{0f, 1f}, new Color[]{lightCol, darkCol});
        g2.setPaint(gp);
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
    }
}