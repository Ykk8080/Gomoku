import java.util.Scanner;

public class Main {
    private Board board;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private GameRule gameRule;
    private Scanner scanner;

    public Main() {
        this.board = new Board();
        this.player1 = new Player("Player 1", Piece.BLACK);
        this.player2 = new Player("Player 2", Piece.WHITE);
        this.currentPlayer = player1;
        this.gameRule = new GameRule();
        this.scanner = new Scanner(System.in);
    }

    public void startGame() {
        System.out.println("=== Gomoku Game Started ===");
        System.out.println("Player 1 uses O (Black), Player 2 uses X (White)");
        System.out.println("Input format: row column (e.g., 5 5)");
        System.out.println("Input -1 -1 to quit the game\n");

        board.display();

        while (true) {
            System.out.printf("%s(%c), please enter your move: ", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol());
            int row = scanner.nextInt();
            int col = scanner.nextInt();

            if (row == -1 && col == -1) {
                System.out.println("Game exited");
                break;
            }

            if (board.placePiece(row, col, currentPlayer.getPieceType())) {
                board.display();

                if (gameRule.checkWin(board, row, col, currentPlayer.getPieceType())) {
                    System.out.printf("Congratulations %s(%c) wins!\n", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol());
                    break;
                }

                if (gameRule.isBoardFull(board)) {
                    System.out.println("Board is full, game tied!");
                    break;
                }

                // Switch player
                currentPlayer = (currentPlayer == player1) ? player2 : player1;
            } else {
                System.out.println("Invalid move, please try again!");
            }
        }

        scanner.close();
    }

    public static void main(String[] args) {
        Main game = new Main();
        game.startGame();
    }
}
