import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class BattleshipGUI extends JFrame {

    private static final int GRID = Board.SIZE;
    private static final Color COLOR_BLANK  = new Color(100, 180, 255);
    private static final Color COLOR_HIT    = new Color(220, 60,  60);
    private static final Color COLOR_MISS   = new Color(255, 230, 80);
    private static final Color COLOR_BG     = new Color(15,  30,  60);
    private static final Color COLOR_PANEL  = new Color(25,  50,  90);
    private static final Font  FONT_CELL    = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font  FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font  FONT_VALUE   = new Font("Segoe UI", Font.BOLD, 22);

    private GameController controller;
    private JButton[][]    cellButtons;

    private JLabel lblMissStreak;
    private JLabel lblStrikeCount;
    private JLabel lblTotalMiss;
    private JLabel lblTotalHit;

    public BattleshipGUI() {
        controller = new GameController();
        initUI();
    }

    private void initUI() {
        setTitle("Battleship");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_BG);

        add(buildTitlePanel(),  BorderLayout.NORTH);
        add(buildGridPanel(),   BorderLayout.CENTER);
        add(buildStatusPanel(), BorderLayout.EAST);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private JPanel buildTitlePanel() {
        JPanel p = new JPanel();
        p.setBackground(COLOR_BG);
        JLabel lbl = new JLabel("⚓  BATTLESHIP", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lbl.setForeground(Color.WHITE);
        lbl.setBorder(new EmptyBorder(12, 0, 4, 0));
        p.add(lbl);
        return p;
    }

    private JPanel buildGridPanel() {
        JPanel grid = new JPanel(new GridLayout(GRID, GRID, 3, 3));
        grid.setBackground(new Color(10, 20, 50));
        grid.setBorder(new EmptyBorder(8, 12, 8, 8));
        cellButtons = new JButton[GRID][GRID];

        for (int r = 0; r < GRID; r++) {
            for (int c = 0; c < GRID; c++) {
                JButton btn = new JButton("~");
                btn.setFont(FONT_CELL);
                btn.setBackground(COLOR_BLANK);
                btn.setForeground(new Color(30, 80, 160));
                btn.setFocusPainted(false);
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                btn.setPreferredSize(new Dimension(52, 52));

                final int row = r, col = c;
                btn.addActionListener(e -> handleCellClick(row, col));

                cellButtons[r][c] = btn;
                grid.add(btn);
            }
        }
        return grid;
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        panel.add(makeStatBlock("MISS STREAK", "0", true));
        panel.add(Box.createVerticalStrut(20));
        panel.add(makeStatBlock("STRIKES", "0", true));
        panel.add(Box.createVerticalStrut(20));
        panel.add(makeStatBlock("TOTAL MISSES", "0", false));
        panel.add(Box.createVerticalStrut(20));
        panel.add(makeStatBlock("TOTAL HITS", "0", false));

        return panel;
    }

    private JPanel makeStatBlock(String labelText, String initial, boolean isStreak) {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setBackground(COLOR_PANEL);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(new Color(160, 200, 255));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel val = new JLabel(initial);
        val.setFont(FONT_VALUE);
        val.setForeground(Color.WHITE);
        val.setAlignmentX(Component.CENTER_ALIGNMENT);

        block.add(lbl);
        block.add(val);

        switch (labelText) {
            case "MISS STREAK":  lblMissStreak  = val; break;
            case "STRIKES":      lblStrikeCount = val; break;
            case "TOTAL MISSES": lblTotalMiss   = val; break;
            case "TOTAL HITS":   lblTotalHit    = val; break;
        }
        return block;
    }

    private JPanel buildButtonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        p.setBackground(COLOR_BG);

        JButton playAgain = new JButton("▶  Play Again");
        styleButton(playAgain, new Color(50, 180, 100));
        playAgain.addActionListener(e -> promptPlayAgain());

        JButton quit = new JButton("✕  Quit");
        styleButton(quit, new Color(200, 60, 60));
        quit.addActionListener(e -> promptQuit());

        p.add(playAgain);
        p.add(quit);
        return p;
    }

    private void styleButton(JButton b, Color bg) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(140, 40));
    }

    private void handleCellClick(int row, int col) {
        if (controller.isGameOver()) return;

        ShotResult result = controller.fire(row, col);
        updateCellDisplay(row, col, result.hit);
        updateStatusLabels(result);

        if (result.hit && result.shipSunk && !result.won) {
            JOptionPane.showMessageDialog(this,
                    "💥 You sunk a ship!", "Ship Sunk!", JOptionPane.INFORMATION_MESSAGE);
        }

        if (result.won) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "🎉 You WIN! All ships sunk!\nPlay again?",
                    "Victory!", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) startNewGame();
            else System.exit(0);
        } else if (result.lost) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "💀 You LOSE! 3 strikes!\nPlay again?",
                    "Game Over", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) startNewGame();
            else System.exit(0);
        }
    }

    private void updateCellDisplay(int row, int col, boolean hit) {
        JButton btn = cellButtons[row][col];
        btn.setEnabled(false);
        if (hit) {
            btn.setText("✕");
            btn.setBackground(COLOR_HIT);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setText("M");
            btn.setBackground(COLOR_MISS);
            btn.setForeground(new Color(100, 80, 0));
        }
    }

    private void updateStatusLabels(ShotResult r) {
        lblMissStreak.setText(String.valueOf(r.missStreak));
        lblStrikeCount.setText(String.valueOf(r.strikeCount));
        lblTotalMiss.setText(String.valueOf(r.totalMisses));
        lblTotalHit.setText(String.valueOf(r.totalHits));

        if (r.missStreak >= 4)      lblMissStreak.setForeground(new Color(255, 80, 80));
        else if (r.missStreak >= 3) lblMissStreak.setForeground(new Color(255, 180, 0));
        else                        lblMissStreak.setForeground(Color.WHITE);

        if (r.strikeCount >= 2) lblStrikeCount.setForeground(new Color(255, 80, 80));
        else                    lblStrikeCount.setForeground(Color.WHITE);
    }

    private void startNewGame() {
        controller.newGame();
        for (int r = 0; r < GRID; r++) {
            for (int c = 0; c < GRID; c++) {
                JButton btn = cellButtons[r][c];
                btn.setText("~");
                btn.setBackground(COLOR_BLANK);
                btn.setForeground(new Color(30, 80, 160));
                btn.setEnabled(true);
            }
        }
        lblMissStreak.setText("0");
        lblStrikeCount.setText("0");
        lblTotalMiss.setText("0");
        lblTotalHit.setText("0");
        lblMissStreak.setForeground(Color.WHITE);
        lblStrikeCount.setForeground(Color.WHITE);
    }

    private void promptPlayAgain() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to start a new game?",
                "Play Again", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) startNewGame();
    }

    private void promptQuit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit?",
                "Quit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) System.exit(0);
    }
}