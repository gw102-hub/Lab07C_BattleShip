public class GameController {
    public static final int MAX_MISSES_IN_ROW = 5;
    public static final int MAX_STRIKES       = 3;

    private Board board;
    private int missStreak;
    private int strikeCount;
    private int totalHits;
    private int totalMisses;
    private boolean gameOver;
    private boolean playerWon;

    public GameController() {
        board = new Board();
        resetCounters();
    }

    public void newGame() {
        board.reset();
        resetCounters();
    }

    private void resetCounters() {
        missStreak  = 0;
        strikeCount = 0;
        totalHits   = 0;
        totalMisses = 0;
        gameOver    = false;
        playerWon   = false;
    }

    public ShotResult fire(int row, int col) {
        if (gameOver) throw new IllegalStateException("Game is already over.");

        Cell result = board.fire(row, col);
        Ship hitShip = board.getShipAt(row, col);

        boolean hit     = (result == Cell.HIT);
        boolean sunk    = false;
        boolean won     = false;
        boolean lost    = false;
        boolean newStrike = false;

        if (hit) {
            totalHits++;
            missStreak = 0;
            if (hitShip != null && hitShip.isSunk()) {
                sunk = true;
                if (board.allShipsSunk()) {
                    won = true;
                    gameOver = true;
                    playerWon = true;
                }
            }
        } else {
            totalMisses++;
            missStreak++;
            if (missStreak >= MAX_MISSES_IN_ROW) {
                strikeCount++;
                missStreak = 0;
                newStrike = true;
                if (strikeCount >= MAX_STRIKES) {
                    lost = true;
                    gameOver = true;
                    playerWon = false;
                }
            }
        }

        return new ShotResult(hit, sunk, won, lost, newStrike,
                missStreak, strikeCount, totalHits, totalMisses);
    }

    public Board  getBoard()       { return board; }
    public int    getMissStreak()  { return missStreak; }
    public int    getStrikeCount() { return strikeCount; }
    public int    getTotalHits()   { return totalHits; }
    public int    getTotalMisses() { return totalMisses; }
    public boolean isGameOver()   { return gameOver; }
    public boolean isPlayerWon()  { return playerWon; }
}