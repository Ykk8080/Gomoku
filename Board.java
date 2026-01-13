public class Board {
    private static final int DEFAULT_SIZE = 15;
    private final int size;
    private final Piece[][] grid;

    public Board() {
        this(DEFAULT_SIZE);
    }

    public Board(int size) {
        this.size = size;
        this.grid = new Piece[size][size];
        initializeBoard();
    }

    private void initializeBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = Piece.EMPTY;
            }
        }
    }

    public int getSize() {
        return size;
    }

    public Piece getPiece(int row, int col) {
        if (isValidPosition(row, col)) {
            return grid[row][col];
        }
        return null;
    }

    public boolean placePiece(int row, int col, Piece piece) {
        if (isValidPosition(row, col) && grid[row][col] == Piece.EMPTY) {
            grid[row][col] = piece;
            return true;
        }
        return false;
    }

    private boolean isValidPosition(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public void display() {
        // 打印列号
        System.out.print("    ");
        for (int i = 0; i < size; i++) {
            System.out.printf("%2d ", i);
        }
        System.out.println();

        // 打印棋盘
        for (int i = 0; i < size; i++) {
            // 打印行号
            System.out.printf("%2d  ", i);
            
            for (int j = 0; j < size; j++) {
                System.out.print(grid[i][j].getSymbol() + "  ");
            }
            System.out.println();
        }
    }
}
