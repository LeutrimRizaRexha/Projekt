package solver;
import java.util.ArrayList;

public class Solver implements SudokuSolver{
    public int[][] grid;

    public Solver(int[][] grid){
        this.grid = grid; 
    }
//=========================================================================================================================
//										HELP METHODS
//=========================================================================================================================
	static void indexBoundError(int row, int col, int lowrBound, int upprBound){
		if (lowrBound > row | row > upprBound){
				throw new IndexOutOfBoundsException("row index out of bound");
			}
		if (lowrBound>col | col > upprBound){
				throw new IndexOutOfBoundsException("col index out of bound");
		}
	}
	static void digitArgumentError(int row, int col, int lowrBound, int upprBound){
		if (lowrBound > row | row > upprBound){
				throw new IllegalArgumentException("row dimension out of bound");
			}
		if (lowrBound> col | col > upprBound){
				throw new IllegalArgumentException("col dimension out of bound");
		}
	}
	//---------------------------------------------------------------------------------------------------------------------
	public ArrayList<Integer> inBox(int row, int col){
		int boxStartRow = (row / 3) * 3;
		int boxStartCol = (col / 3) * 3;

		ArrayList<Integer> box = new ArrayList<>();

		for (int r = boxStartRow; r < boxStartRow + 3; r++) {
			for (int c = boxStartCol; c < boxStartCol + 3; c++) {
				box.add(grid[r][c]);
			}
		}
		return box;
	}
//=========================================================================================================================
//=========================================================================================================================


    /**
	 * Solves the sudoku.
	 * 
	 * @return true if the sudoku is solveable
	 */
	@Override
	public boolean solve() {
			return solve(0, 0);
	}
	
	private boolean solve(int r, int c) {
		// Base case
		if (r == 9) {
			return true;
		}

		// Move to the next row
		if (c == 9) {
			return solve(r + 1, 0);
		}

		// Already filled by the user
		if (get(r, c) != 0) {
			return isValid(r, c) && solve(r, c + 1);
		}

		// Empty cell
		for (int x = 1; x <= 9; x++) {

			set(r, c, x); // Choose

			if (isValid(r, c) && solve(r, c + 1)) {
				return true;
			}

			clear(r, c); // Backtrack
		}

		return false;
	}

	/* 
	public boolean solve(){
		for (int r = 0; r < this.grid.length; r++) {
			for (int c = 0; c < this.grid.length; c++) {

				if (this.get(r, c) == 0) {

					for (int x = 1; x < 10; x++) {

						this.set(r, c, x); // Choose

						if (this.isValid(r, c)) {
							if (solve()) { // Explore
								return true;
							}
						}

						this.set(r, c, 0); // Backtrack
					}

					return false;
				}
			}
		}

		return true;
	}
	*/
	
	/**
	 * Puts digit in the box row, col. The digit 0 represents an empty box.
	 * 
	 * @param row   The row
	 * @param col   The column
	 * @param digit The digit to insert in box row, col
	 * @throws IndexOutOfBoundsException if row or col is outside the range[0..8]
	 * @throws IllegalArgumentException if digit is outside the range [0..9]
	 */
	@Override
	public void set(int row, int col, int digit){
		if (digit > 9 | 0> digit){
			throw new IllegalArgumentException("m contains value not in range [0, 1, ..., 9]");
		}
		indexBoundError(row, col, 0, 8);
		this.grid[row][col] = digit;
	}

	/**
	 * Returns the digit in the box row, col.
	 * 
	 * @param row The row
	 * @param col The column
	 * @throws IndexOutOfBoundsException if row or col is outside the range[0..8]
	 * @return the digit in box row, col or 0 if the box i empty
	 */
	@Override
	public int get(int row, int col){
		indexBoundError(row, col, 0, 8);
		return this.grid[row][col];
	}

	/**
	 * Clears the digit in the box row, col.
	 * 
	 * @param row The row
	 * @param col The column
	 * @throws IndexOutOfBoundsException if row or col is outside the range[0..8]
	 */
	@Override
	public void clear(int row, int col){
		indexBoundError(row, col, 0, 8);
		this.grid[row][col] = 0;
	}


	/**
	 * Clears all digits in the sudoku.
	 */
	@Override
	public void clearAll(){
		this.grid = new int[9][9];
	}

	/**
	 * Checks that the digit in the box row, col follows the sudoku rules.
	 * 
	 * @param row The row
	 * @param col The column
	 * @throws IndexOutOfBoundsException if row or col is outside the range [0..8]
	 * @return true if the box is empty or if the digit in the box row, col follows 
	 * the sudoku rules.
	 */
	@Override
	public boolean isValid(int row, int col){
        indexBoundError(row, col, 0, 8);

        int a = this.grid[row][col];

        if (a == 0) {
            return true;
        }

        // Temporarily remove the digit
        this.grid[row][col] = 0;

        ArrayList<Integer> Row = new ArrayList<>();
        ArrayList<Integer> Col = new ArrayList<>();
        ArrayList<Integer> Box = this.inBox(row, col);

        for (int n : this.grid[row]) {
            Row.add(n);
        }

        for (int r = 0; r < this.grid.length; r++) {
            Col.add(this.grid[r][col]);
        }

        // Restore the original digit
        this.grid[row][col] = a;

        return !(Row.contains(a) ||
                Col.contains(a) ||
                Box.contains(a));
	}

	/**
	 * Checks that all filled in digits follows the the sudoku rules.
	 * 
	 * @return true if all filled in digits follows the the sudoku rules
	 */
	@Override
	public boolean isAllValid(){
		boolean state;
		for (int r = 0; r < this.grid.length; r++){
			for (int c =0; c < this.grid.length; c++){
				state = this.isValid(r, c);
				if (!state){
					return state;
				}
			}
		}
		return true;
	}

	/**
	 * Fills the grid with the digits in m. The digit 0 represents an empty box.
	 * 
	 * @param m the matrix with the digits to insert
	 * @throws IllegalArgumentException if m has the wrong dimension or contains
	 *                                  values outside the range [0..9]
	 */
	@Override
	public void setGrid(int[][] m) {

		if (m == null || m.length != 9) {
			throw new IllegalArgumentException(
				"Matrix must have 9 rows"
			);
		}

		int[][] copy = new int[9][9];
		for (int r = 0; r < 9; r++) {
			if (m[r] == null || m[r].length != 9) {
				throw new IllegalArgumentException(
					"Each row must have 9 columns"
				);
			}
			for (int c = 0; c < 9; c++) {
				int a = m[r][c];
				if (a < 0 || a > 9) {
					throw new IllegalArgumentException(
						"Digit outside range [0..9]"
					);
				}
				copy[r][c] = a;
			}
		}

		this.grid = copy;
	}


	

	/**
	 * Returns a matix with all digits in the sudoku grid.
	 * 
	 * @return a matix with all digits in the sudoku grid
	 */
	@Override
	public int[][] getGrid() {

		int[][] copy = new int[9][9];

		for (int r = 0; r < 9; r++) {
			copy[r] = this.grid[r].clone();
		}

		return copy;
	}

	public static void main(String[] args) {
		int[][] board = new int[][] {
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 1, 0, 1, 0, 0, 0, 0, 0, 0 }
		};
		
		Solver solver = new Solver(board);
		System.out.println(solver.isValid(0, 0));
		System.out.println(solver.isAllValid());
	}
}
