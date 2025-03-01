import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

// PuzzlePiece class representing a single puzzle piece
class PuzzlePiece {
    private int id;
    private String image;
    private int x, y;

    public PuzzlePiece(int id, String image) {
        this.id = id;
        this.image = image;
        this.x = -1; // Initially out of bounds
        this.y = -1; // Initially out of bounds
    }

    public int getId() {
        return id;
    }

    public String getImage() {
        return image;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int[] getPosition() {
        return new int[] {x, y};
    }
}

// PuzzleBoard class representing the game board
class PuzzleBoard {
    private static final int SIZE = 4; // 4x4 grid for the puzzle
    private PuzzlePiece[][] board;

    public PuzzleBoard() {
        board = new PuzzlePiece[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = null; // Initially all empty
            }
        }
    }

    public boolean placePiece(PuzzlePiece piece, int x, int y) {
        if (x < 0 || x >= SIZE || y < 0 || y >= SIZE || board[x][y] != null) {
            return false; // Position invalid or already occupied
        }
        board[x][y] = piece;
        piece.setPosition(x, y);
        return true;
    }

    public boolean removePiece(PuzzlePiece piece) {
        int[] pos = piece.getPosition();
        int x = pos[0], y = pos[1];
        if (board[x][y] != null) {
            board[x][y] = null;
            return true;
        }
        return false;
    }

    public boolean isPuzzleComplete() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] == null) {
                    return false; // The puzzle is not yet complete
                }
            }
        }
        return true; // All cells are filled, puzzle is complete
    }

    public PuzzlePiece[][] getBoard() {
        return board;
    }
}

// PuzzleGame class to manage the game logic
class PuzzleGame {
    private PuzzleBoard board;
    private Queue<PuzzlePiece> pieceQueue;
    private Stack<PuzzlePiece> undoStack;

    public PuzzleGame() {
        board = new PuzzleBoard();
        pieceQueue = new LinkedList<>();
        undoStack = new Stack<>();
        generatePuzzlePieces();
    }

    private void generatePuzzlePieces() {
        // Generate 16 puzzle pieces (4x4 puzzle)
        for (int i = 0; i < 16; i++) {
            pieceQueue.offer(new PuzzlePiece(i + 1, "Piece " + (i + 1)));
        }
    }

    public boolean placePiece(int x, int y) {
        if (pieceQueue.isEmpty()) {
            return false; // No pieces left to place
        }
        PuzzlePiece piece = pieceQueue.poll();
        if (board.placePiece(piece, x, y)) {
            undoStack.push(piece);
            return true;
        }
        return false;
    }

    public boolean undoMove() {
        if (!undoStack.isEmpty()) {
            PuzzlePiece piece = undoStack.pop();
            board.removePiece(piece);
            pieceQueue.offer(piece); // Return piece to the queue
            return true;
        }
        return false;
    }

    public boolean isPuzzleComplete() {
        return board.isPuzzleComplete();
    }

    public PuzzleBoard getBoard() {
        return board;
    }
}

// PuzzleGameGUI class to handle the user interface
public class PuzzleGameGUI extends JFrame {
    private PuzzleGame game;
    private JPanel puzzlePanel;
    private JButton[][] puzzleButtons;
    private JButton undoButton;

    public PuzzleGameGUI() {
        game = new PuzzleGame();
        setTitle("Puzzle Game");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create the puzzle buttons (grid)
        puzzlePanel = new JPanel();
        puzzlePanel.setLayout(new GridLayout(4, 4));
        puzzleButtons = new JButton[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                puzzleButtons[i][j] = new JButton("");
                puzzleButtons[i][j].setFont(new Font("Arial", Font.PLAIN, 20));
                puzzleButtons[i][j].setFocusPainted(false);
                final int x = i, y = j;
                puzzleButtons[i][j].addActionListener(e -> placePiece(x, y));
                puzzlePanel.add(puzzleButtons[i][j]);
            }
        }

        // Undo Button
        undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> undoMove());
        
        this.add(puzzlePanel, BorderLayout.CENTER);
        this.add(undoButton, BorderLayout.SOUTH);
    }

    private void placePiece(int x, int y) {
        if (game.placePiece(x, y)) {
            PuzzlePiece piece = game.getBoard().getBoard()[x][y];
            puzzleButtons[x][y].setText(piece.getImage());
        }
        if (game.isPuzzleComplete()) {
            JOptionPane.showMessageDialog(this, "Puzzle Completed!", "Victory", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void undoMove() {
        if (game.undoMove()) {
            // Clear the board's UI by updating the buttons
            updatePuzzleBoard();
        }
    }

    private void updatePuzzleBoard() {
        PuzzlePiece[][] board = game.getBoard().getBoard();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (board[i][j] == null) {
                    puzzleButtons[i][j].setText("");
                } else {
                    puzzleButtons[i][j].setText(board[i][j].getImage());
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PuzzleGameGUI gui = new PuzzleGameGUI();
            gui.setVisible(true);
        });
    }
}
