package Cyberpunk;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class cyberminigame {
    /** Fills every cell in the board with a random number from 1 to 3. */
    public static void makeboard(int[][] board) {
        Random random = new Random();
        for (int x = 0; x < board.length; x++) {
            for (int y = 0; y < board[x].length; y++) {
                board[x][y] = random.nextInt(3) + 1;
            }
        }
    }

    /** Creates and fills the board, then opens its visual interface. */
    public static void main(String[] args) {
        int n = 5;
        int[][] board = new int[n][n];
        makeboard(board);
        SwingUtilities.invokeLater(() -> showBoard(board));
    }

    /** Builds and displays the board window, including its arrow-key controls. */
    private static void showBoard(int[][] board) {
        BoardPanel boardPanel = new BoardPanel(board);
        Deque<int[]> moves = new ArrayDeque<>();

        bindMove(boardPanel, moves, "LEFT", "moveLeft", 0, -1);
        bindMove(boardPanel, moves, "RIGHT", "moveRight", 0, 1);
        bindMove(boardPanel, moves, "UP", "moveUp", -1, 0);
        bindMove(boardPanel, moves, "DOWN", "moveDown", 1, 0);

        Timer moveLoop = new Timer(16, event -> {
            int[] move;
            while ((move = moves.pollFirst()) != null) {
                boardPanel.moveSelection(move[0], move[1]);
            }
        });

        JFrame frame = new JFrame("Board Navigator");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                moveLoop.stop();
            }
        });
        frame.add(boardPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        moveLoop.start();
    }

    /** Associates an arrow key with a row and column movement. */
    private static void bindMove(JPanel panel, Deque<int[]> moves, String key,
            String actionName, int rowChange, int columnChange) {
        InputMap inputMap = panel.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = panel.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(key), actionName);
        actionMap.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                moves.addLast(new int[] {rowChange, columnChange});
            }
        });
    }

    private static class BoardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int CELL_SIZE = 80;
        private static final int PADDING = 24;
        private static final int GRID_TOP = 56;
        private final int[][] board;
        private int selectedRow;
        private int selectedColumn;

        /** Creates a panel for drawing the board and current selection. */
        private BoardPanel(int[][] board) {
            this.board = board;
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(
                    PADDING * 2 + board[0].length * CELL_SIZE,
                    GRID_TOP + board.length * CELL_SIZE + 48));
            setFocusable(true);
        }

        /** Moves the selected cell by the given offsets, keeping it on the board. */
        private void moveSelection(int rowChange, int columnChange) {
            selectedRow = Math.max(0,
                    Math.min(board.length - 1, selectedRow + rowChange));
            selectedColumn = Math.max(0,
                    Math.min(board[selectedRow].length - 1, selectedColumn + columnChange));
            repaint();
        }

        /** Draws the board values and visually highlights the selected cell. */
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            g.drawString("Use the arrow keys to move", PADDING, 32);

            for (int row = 0; row < board.length; row++) {
                for (int column = 0; column < board[row].length; column++) {
                    int x = PADDING + column * CELL_SIZE;
                    int y = GRID_TOP + row * CELL_SIZE;
                    boolean selected = row == selectedRow && column == selectedColumn;

                    g.setColor(selected ? new Color(255, 220, 110) : new Color(235, 239, 244));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g.setColor(selected ? new Color(190, 110, 0) : Color.GRAY);
                    g.drawRect(x, y, CELL_SIZE, CELL_SIZE);

                    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
                    String value = Integer.toString(board[row][column]);
                    int textX = x + (CELL_SIZE - g.getFontMetrics().stringWidth(value)) / 2;
                    int textY = y + (CELL_SIZE + g.getFontMetrics().getAscent()) / 2 - 4;
                    g.setColor(Color.BLACK);
                    g.drawString(value, textX, textY);
                }
            }

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            g.drawString("Row: " + (selectedRow + 1)
                    + "  Column: " + (selectedColumn + 1)
                    + "  Value: " + board[selectedRow][selectedColumn],
                    PADDING, GRID_TOP + board.length * CELL_SIZE + 28);
            g.dispose();
        }
    }
}
