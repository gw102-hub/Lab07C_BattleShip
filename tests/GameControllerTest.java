import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameControllerTest {

    private GameController controller;

    @BeforeEach
    public void setUp() {
        controller = new GameController();
    }

    @Test
    public void testNewGame() {
        fireAtShipCell();
        fireAtEmptyCell();
        controller.newGame();
        assertEquals(0, controller.getMissStreak());
        assertEquals(0, controller.getStrikeCount());
        assertEquals(0, controller.getTotalHits());
        assertEquals(0, controller.getTotalMisses());
        assertFalse(controller.isGameOver());
    }

    @Test
    public void testFire() {
        int[] empty = findEmptyCell();
        ShotResult miss = controller.fire(empty[0], empty[1]);
        assertFalse(miss.hit);
        assertEquals(1, controller.getTotalMisses());

        int[] ship = findShipCell();
        ShotResult hit = controller.fire(ship[0], ship[1]);
        assertTrue(hit.hit);
        assertEquals(1, controller.getTotalHits());
        assertEquals(0, hit.missStreak);

        fireMisses(15);
        assertThrows(IllegalStateException.class, () -> controller.fire(0, 0));
    }

    @Test
    public void testGetBoard() {
        assertNotNull(controller.getBoard());
    }

    @Test
    public void testGetMissStreak() {
        assertEquals(0, controller.getMissStreak());
        fireAtEmptyCell();
        assertEquals(1, controller.getMissStreak());
    }

    @Test
    public void testGetStrikeCount() {
        assertEquals(0, controller.getStrikeCount());
        fireMisses(5);
        assertEquals(1, controller.getStrikeCount());
    }

    @Test
    public void testGetTotalHits() {
        assertEquals(0, controller.getTotalHits());
        fireAtShipCell();
        assertEquals(1, controller.getTotalHits());
    }

    @Test
    public void testGetTotalMisses() {
        assertEquals(0, controller.getTotalMisses());
        fireAtEmptyCell();
        assertEquals(1, controller.getTotalMisses());
    }

    @Test
    public void testIsGameOver() {
        assertFalse(controller.isGameOver());
        fireMisses(15);
        assertTrue(controller.isGameOver());
    }

    @Test
    public void testIsPlayerWon() {
        assertFalse(controller.isPlayerWon());
        sinkAllShips();
        assertTrue(controller.isPlayerWon());
    }

    private int[] findEmptyCell() {
        Board b = controller.getBoard();
        for (int r = 0; r < Board.SIZE; r++)
            for (int c = 0; c < Board.SIZE; c++)
                if (b.getShipAt(r, c) == null && b.getCell(r, c) == Cell.BLANK)
                    return new int[]{r, c};
        throw new IllegalStateException("No empty cell found");
    }

    private int[] findShipCell() {
        Board b = controller.getBoard();
        for (int r = 0; r < Board.SIZE; r++)
            for (int c = 0; c < Board.SIZE; c++)
                if (b.getShipAt(r, c) != null && b.getCell(r, c) == Cell.BLANK)
                    return new int[]{r, c};
        throw new IllegalStateException("No ship cell found");
    }

    private void fireAtEmptyCell() {
        int[] c = findEmptyCell();
        controller.fire(c[0], c[1]);
    }

    private void fireAtShipCell() {
        int[] c = findShipCell();
        controller.fire(c[0], c[1]);
    }

    private void fireMisses(int count) {
        int fired = 0;
        for (int r = 0; r < Board.SIZE && fired < count; r++)
            for (int c = 0; c < Board.SIZE && fired < count; c++)
                if (controller.getBoard().getShipAt(r, c) == null
                        && controller.getBoard().getCell(r, c) == Cell.BLANK
                        && !controller.isGameOver()) {
                    controller.fire(r, c);
                    fired++;
                }
    }

    private void sinkAllShips() {
        for (int r = 0; r < Board.SIZE; r++)
            for (int c = 0; c < Board.SIZE; c++)
                if (controller.getBoard().getShipAt(r, c) != null
                        && controller.getBoard().getCell(r, c) == Cell.BLANK
                        && !controller.isGameOver())
                    controller.fire(r, c);
    }
}