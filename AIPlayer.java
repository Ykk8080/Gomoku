public class AIPlayer extends Player {
    private AIStrategy strategy;

    public AIPlayer(String name, Piece pieceType, AIStrategy strategy) {
        super(name, pieceType);
        this.strategy = strategy;
    }

    @Override
    public boolean isAI() {
        return true;
    }

    public Position calculateMove(Board board) {
        return strategy.calculateBestMove(board, getPieceType());
    }

    public AIStrategy getStrategy() {
        return strategy;
    }
}
