import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class TicTacToe {
    private int boardWidth = 600;
    private int boardHeight = 700; // Increased for reset button

    private JFrame frame = new JFrame("Tic Tac Toe");
    private JLabel textLabel = new JLabel();
    private JPanel textPanel = new JPanel();
    private JPanel boardPanel = new JPanel();
    private JPanel buttonPanel = new JPanel();
    private JButton[][] board = new JButton[3][3];
    private JButton resetButton = new JButton("Reset Game");

    private String playerX = "X";
    private String playerO = "O";
    private String currentPlayer = playerX;

    private boolean gameOver = false;
    private int movesCount = 0;
    private int xWins = 0;
    private int oWins = 0;
    private int ties = 0;

    public TicTacToe() {
        initializeFrame();
        setupTextPanel();
        setupBoardPanel();
        setupButtonPanel();
        frame.setVisible(true);
    }

    private void initializeFrame() {
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
    }

    private void setupTextPanel() {
        textLabel.setBackground(Color.darkGray);
        textLabel.setForeground(Color.white);
        textLabel.setFont(new Font("Ink Free", Font.BOLD, 50));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        updateScoreDisplay();
        textLabel.setOpaque(true);

        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel);
        frame.add(textPanel, BorderLayout.NORTH);
    }

    private void setupBoardPanel() {
        boardPanel.setLayout(new GridLayout(3, 3));
        boardPanel.setBackground(Color.black);
        frame.add(boardPanel, BorderLayout.CENTER);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                JButton tile = new JButton();
                board[i][j] = tile;
                boardPanel.add(tile);

                tile.setBackground(Color.darkGray);
                tile.setForeground(Color.white);
                tile.setFont(new Font("MV Boli", Font.BOLD, 120));
                tile.setFocusable(false);
                tile.setBorder(BorderFactory.createLineBorder(Color.gray, 3));

                final int row = i;
                final int col = j;

                tile.addActionListener(e -> handleTileClick(row, col));
            }
        }
    }

    private void setupButtonPanel() {
        buttonPanel.setLayout(new FlowLayout());
        resetButton.setFont(new Font("Arial", Font.BOLD, 20));
        resetButton.setFocusable(false);
        resetButton.addActionListener(e -> resetGame());

        buttonPanel.add(resetButton);
        frame.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void handleTileClick(int row, int col) {
        if (gameOver)
            return;

        JButton tile = board[row][col];
        if (tile.getText().equals("")) {
            tile.setText(currentPlayer);
            movesCount++;

            if (checkWinner(row, col)) {
                handleWin();
            } else if (movesCount == 9) {
                handleTie();
            } else {
                switchPlayer();
            }
        }
    }

    private boolean checkWinner(int lastRow, int lastCol) {
        // Check row
        if (board[lastRow][0].getText().equals(currentPlayer) &&
                board[lastRow][1].getText().equals(currentPlayer) &&
                board[lastRow][2].getText().equals(currentPlayer)) {
            highlightWinningTiles(lastRow, 0, lastRow, 1, lastRow, 2);
            return true;
        }

        // Check column
        if (board[0][lastCol].getText().equals(currentPlayer) &&
                board[1][lastCol].getText().equals(currentPlayer) &&
                board[2][lastCol].getText().equals(currentPlayer)) {
            highlightWinningTiles(0, lastCol, 1, lastCol, 2, lastCol);
            return true;
        }

        // Check main diagonal
        if (lastRow == lastCol &&
                board[0][0].getText().equals(currentPlayer) &&
                board[1][1].getText().equals(currentPlayer) &&
                board[2][2].getText().equals(currentPlayer)) {
            highlightWinningTiles(0, 0, 1, 1, 2, 2);
            return true;
        }

        // Check anti-diagonal
        if (lastRow + lastCol == 2 &&
                board[0][2].getText().equals(currentPlayer) &&
                board[1][1].getText().equals(currentPlayer) &&
                board[2][0].getText().equals(currentPlayer)) {
            highlightWinningTiles(0, 2, 1, 1, 2, 0);
            return true;
        }

        return false;
    }

    private void highlightWinningTiles(int r1, int c1, int r2, int c2, int r3, int c3) {
        board[r1][c1].setBackground(Color.green);
        board[r2][c2].setBackground(Color.green);
        board[r3][c3].setBackground(Color.green);

        board[r1][c1].setForeground(Color.red);
        board[r2][c2].setForeground(Color.red);
        board[r3][c3].setForeground(Color.red);
    }

    private void handleWin() {
        gameOver = true;
        if (currentPlayer.equals(playerX)) {
            xWins++;
        } else {
            oWins++;
        }
        updateScoreDisplay();

        // Add winning animation
        new Timer(500, new ActionListener() {
            int blinkCount = 0;

            public void actionPerformed(ActionEvent e) {
                if (blinkCount < 3) {
                    textLabel.setForeground(blinkCount % 2 == 0 ? Color.yellow : Color.white);
                    blinkCount++;
                } else {
                    ((Timer) e.getSource()).stop();
                    textLabel.setForeground(Color.white);
                }
            }
        }).start();
    }

    private void handleTie() {
        gameOver = true;
        ties++;
        updateScoreDisplay();
        textLabel.setForeground(Color.orange);

        // Flash all tiles for tie
        new Timer(300, new ActionListener() {
            int blinkCount = 0;

            public void actionPerformed(ActionEvent e) {
                if (blinkCount < 4) {
                    Color bg = blinkCount % 2 == 0 ? Color.orange : Color.darkGray;
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 3; j++) {
                            board[i][j].setBackground(bg);
                        }
                    }
                    blinkCount++;
                } else {
                    ((Timer) e.getSource()).stop();
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 3; j++) {
                            board[i][j].setBackground(Color.darkGray);
                        }
                    }
                }
            }
        }).start();
    }

    private void switchPlayer() {
        currentPlayer = currentPlayer.equals(playerX) ? playerO : playerX;
        updateScoreDisplay();
    }

    private void updateScoreDisplay() {
        String status = gameOver ? (movesCount == 9 ? "Game Over - It's a Tie!" : "Player " + currentPlayer + " Wins!")
                : "Player " + currentPlayer + "'s Turn";

        String score = String.format(" (X: %d | O: %d | Ties: %d)", xWins, oWins, ties);
        textLabel.setText(status + score);
    }

    private void resetGame() {
        gameOver = false;
        movesCount = 0;
        currentPlayer = playerX;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j].setText("");
                board[i][j].setBackground(Color.darkGray);
                board[i][j].setForeground(Color.white);
                board[i][j].setEnabled(true);
            }
        }

        updateScoreDisplay();
        textLabel.setForeground(Color.white);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new TicTacToe();
        });
    }
}