package view;

import controller.ShooterController;
import exception.*;
import model.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class ShooterMainFrame extends JFrame {
    private static final String CARD_TITLE = "TITLE";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(cardLayout);
    private final JPanel gameScreenPanel = new JPanel(new BorderLayout());

    private ShooterGameModel model;
    private ShooterArenaPanel arenaPanel;
    private ShooterController controller;

    private String callsign = "AKMAL";
    private String difficultyMode = "MEDIUM";
    private final Set<Integer> activeKeys = new HashSet<>();
    private boolean mouseFireActive = false;

    public ShooterMainFrame() {
        setTitle("Space Strike : Alien Atttack");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        TitleMenuPanel titlePanel = new TitleMenuPanel(
                this::enterGameFromTitle,
                this::openOptionsDialog
        );

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.setBackground(new Color(14, 28, 52));

        JButton btnMenu = new JButton("Menu Utama");
        JButton btnRestart = new JButton("Mulai Ulang");
        JButton btnSave = new JButton("Simpan CSV");
        JButton btnLoad = new JButton("Muat CSV");
        JButton btnLeaderboard = new JButton("Papan Skor");
        JButton btnOptionsInGame = new JButton("Options");

        topPanel.add(btnMenu);
        topPanel.add(btnRestart);
        topPanel.add(btnSave);
        topPanel.add(btnLoad);
        topPanel.add(btnLeaderboard);
        topPanel.add(btnOptionsInGame);

        model = new ShooterGameModel(callsign, difficultyMode);
        arenaPanel = new ShooterArenaPanel(model);
        controller = new ShooterController(model, arenaPanel);

        gameScreenPanel.add(topPanel, BorderLayout.NORTH);
        gameScreenPanel.add(arenaPanel, BorderLayout.CENTER);

        rootPanel.add(titlePanel, CARD_TITLE);
        rootPanel.add(gameScreenPanel, CARD_GAME);
        add(rootPanel);

        setupInputs();

        btnMenu.addActionListener(e -> {
            controller.stopLoop();
            cardLayout.show(rootPanel, CARD_TITLE);
        });
        btnRestart.addActionListener(e -> {
            startNewSession(callsign, difficultyMode);
            arenaPanel.requestFocusInWindow();
        });
        btnSave.addActionListener(e -> saveSession());
        btnLoad.addActionListener(e -> loadSession());
        btnLeaderboard.addActionListener(e -> showTopScores());
        btnOptionsInGame.addActionListener(e -> openOptionsDialog());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.stopLoop();
                SoundEffects.stopBgm();
            }
        });

        pack();
        setLocationRelativeTo(null);
        cardLayout.show(rootPanel, CARD_TITLE);
        SoundEffects.startBgm();
    }

    private void enterGameFromTitle() {
        startNewSession(callsign, difficultyMode);
        cardLayout.show(rootPanel, CARD_GAME);
        SwingUtilities.invokeLater(arenaPanel::requestFocusInWindow);
    }

    private void openOptionsDialog() {
        JTextField txtName = new JTextField(callsign, 10);
        JComboBox<String> cmbDiff = new JComboBox<>(new String[]{"EASY", "MEDIUM", "HARD", "NIGHTMARE"});
        cmbDiff.setSelectedItem(difficultyMode);

        JCheckBox chkBgm = new JCheckBox("Lagu Latar (BGM) Aktif", !SoundEffects.isBgmMuted());
        JCheckBox chkSfx = new JCheckBox("Sound Effect (SFX) Tembakan & Ledakan Aktif", !SoundEffects.isSfxMuted());

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("Callsign Pilot:"));
        panel.add(txtName);
        panel.add(new JLabel("Tingkat Kesulitan:"));
        panel.add(cmbDiff);
        panel.add(chkBgm);
        panel.add(chkSfx);

        int result = JOptionPane.showConfirmDialog(this, panel, "OPTIONS — Space Strike : Alien Atttack",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String candidate = txtName.getText().trim().toUpperCase();
                if (candidate.length() < 2) {
                    throw new InvalidPilotNameException("Nama pilot minimal 2 karakter agar mudah dikenali di papan skor.");
                }
                callsign = candidate;
                difficultyMode = (String) cmbDiff.getSelectedItem();
                SoundEffects.setBgmMuted(!chkBgm.isSelected());
                SoundEffects.setSfxMuted(!chkSfx.isSelected());
            } catch (InvalidPilotNameException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
            }
        }
        arenaPanel.requestFocusInWindow();
    }

    private void setupInputs() {
        arenaPanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                activeKeys.add(e.getKeyCode());
                if (e.getKeyCode() == KeyEvent.VK_B) {
                    controller.triggerNova();
                }
                controller.updateKeys(activeKeys, mouseFireActive);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                activeKeys.remove(e.getKeyCode());
                controller.updateKeys(activeKeys, mouseFireActive);
            }
        });

        arenaPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                arenaPanel.requestFocusInWindow();
                if (SwingUtilities.isLeftMouseButton(e)) {
                    mouseFireActive = true;
                    controller.updateKeys(activeKeys, mouseFireActive);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    controller.triggerNova();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    mouseFireActive = false;
                    controller.updateKeys(activeKeys, mouseFireActive);
                }
            }
        });
    }

    private void startNewSession(String name, String mode) {
        controller.stopLoop();
        model = new ShooterGameModel(name, mode);
        arenaPanel.setModel(model);
        controller = new ShooterController(model, arenaPanel);
        controller.startLoop();
    }

    private void saveSession() {
        try {
            controller.exportSaveToCsv(new File("save_spacestrike.csv"));
            JOptionPane.showMessageDialog(this, "Progres permainan disimpan ke save_spacestrike.csv.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan berkas: " + ex.getMessage(), "Kesalahan Berkas", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSession() {
        try {
            controller.stopLoop();
            model = controller.importSaveFromCsv(new File("save_spacestrike.csv"));
            arenaPanel.setModel(model);
            controller = new ShooterController(model, arenaPanel);
            controller.startLoop();
            cardLayout.show(rootPanel, CARD_GAME);
            JOptionPane.showMessageDialog(this, "Progres permainan berhasil dimuat kembali.");
        } catch (SaveStateCorruptedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Berkas Rusak", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showTopScores() {
        try {
            List<ScoreEntry> scores = controller.fetchLeaderboard();
            StringBuilder sb = new StringBuilder("=== PAPAN SKOR TERATAS ===\n\n");
            int rank = 1;
            for (ScoreEntry s : scores) {
                sb.append(rank++).append(". ").append(s.getCallsign())
                  .append(" [").append(s.getDifficultyMode()).append("]")
                  .append(" - ").append(s.getScore()).append(" pts (Wave ").append(s.getWaveReached()).append(")\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Papan Skor", JOptionPane.INFORMATION_MESSAGE);
        } catch (ShooterDatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Basis Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShooterMainFrame().setVisible(true));
    }
}