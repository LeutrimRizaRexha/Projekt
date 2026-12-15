package solver;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Font;

import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class Sudokugame {
    private final SudokuSolver solver;

    public Sudokugame(SudokuSolver solver) {
        this.solver = solver;
        SwingUtilities.invokeLater(() -> createWindow());
    }
    
    private void createWindow() {
        JFrame frame = new JFrame("Sudoku");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Container pane = frame.getContentPane();

        /*Grid center */
        JPanel centerGridPanel = new JPanel(new GridLayout(9, 9, 5, 5)); // 5px gaps
        centerGridPanel.setBackground(Color.GRAY);
        JTextField[][] fields = new JTextField[9][9];
        for (int row = 0; row <= 8; row++) {
            for (int col = 0; col <= 8; col++) {
                JTextField field = new JTextField(2);
                field.setFont(new Font("SansSerif", Font.BOLD, 32));
                field.setHorizontalAlignment(JTextField.CENTER);
                if ((row <= 2 && col <= 2)||(row >= 6 && col <= 2)||
                    (row >= 6 && col >= 6)||(row <= 2 && col >= 6)||
                    (row >= 3 && row <= 5 && col >= 3 && col <= 5)) {
                        field.setBackground(Color.ORANGE);
                }
                fields[row][col] = field; 
                centerGridPanel.add(field);
            }
        }
        pane.add(centerGridPanel, BorderLayout.CENTER);

        /*Bottom navi-bar */
        JPanel southPanel = new JPanel();
        JButton solveButton = new JButton("Solve");
        JButton clearButton = new JButton("Clear");
        ButtonGroup sortGroup = new ButtonGroup();
        sortGroup.add(solveButton);
        sortGroup.add(clearButton);
        southPanel.add(solveButton);
        southPanel.add(clearButton);
        pane.add(southPanel, BorderLayout.SOUTH);

        clearButton.addActionListener(e -> {
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    fields[row][col].setText("");
                }
            }
            solver.clearAll();
        });

        solveButton.addActionListener(e -> {
            int[][] inputGrid = new int[9][9];

            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    String text = fields[row][col].getText().trim();
                    if (!text.isEmpty()) {
                        try {
                            int value = Integer.parseInt(text);
                            if (value >= 1 && value <= 9) {
                                inputGrid[row][col] = value;
                            }
                        } catch (NumberFormatException ignored) {
                            // Ignorera ogiltig inmatning så programmet inte kraschar
                        }
                    }
                }
            }

            solver.setGrid(inputGrid);

            if (solver.solve()) {
                int[][] solvedGrid = solver.getGrid();
                for (int row = 0; row < 9; row++) {
                    for (int col = 0; col < 9; col++) {
                        fields[row][col].setText(Integer.toString(solvedGrid[row][col]));
                    }
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Ingen lösning finns.", "Sudoku", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        frame.setPreferredSize(new Dimension(500, 500));
        frame.pack();
        frame.setVisible(true);
    }
    public static void main(String[] args) {
        SudokuSolver solver = new Solver(new int[9][9]);
        new Sudokugame(solver);
    }
}
