import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    private Board board;
    private int emptyRow, emptyCol;
    private int shipRow, shipCol;

    @BeforeEach
    public void setUp() {
        board = new Board();
        emptyRow = emptyCol = shipRow = shipCol = -1;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if (emptyRow == -1 && board.getShipAt(r, c) == null) {
                    emptyRow = r; emptyCol = c;
                }
                if (shipRow == -1 && board.getShipAt(r, c) != null) {
                    shipRow = r; shipCol = c;
                }
            }
        }
    }

    @Test
    public void testReset() {
        board.fire(emptyRow, emptyCol);
        board.reset();
        for (int r = 0; r < Board.SIZE; r++)
            for (int c = 0; c < Board.SIZE; c++)
                assertEquals(Cell.BLANK, board.getCell(r, c));
        assertEquals(0, board.totalHits());
        assertEquals(0, board.totalMisses());
        assertEquals(Board.SHIP_SIZES.length, board.getShips().size());
    }

    @Test
    public void testFire() {
        assertEquals(Cell.MISS, board.fire(emptyRow, emptyCol));
        assertEquals(Cell.HIT, board.fire(shipRow, shipCol));
        assertThrows(IllegalArgumentException.class, () -> board.fire(emptyRow, emptyCol));
    }

    @Test
    public void testGetShipAt() {
        assertNull(board.getShipAt(emptyRow, emptyCol));
        assertNotNull(board.getShipAt(shipRow, shipCol));
    }

    @Test
    public void testGetCell() {
        assertEquals(Cell.BLANK, board.getCell(emptyRow, emptyCol));
        board.fire(emptyRow, emptyCol);
        assertEquals(Cell.MISS, board.getCell(emptyRow, emptyCol));
        board.fire(shipRow, shipCol);
        assertEquals(Cell.HIT, board.getCell(shipRow, shipCol));
    }

    @Test
    public void testAllShipsSunk() {
        assertFalse(board.allShipsSunk());
        for (int r = 0; r < Board.SIZE; r++)
            for (int c = 0; c < Board.SIZE; c++)
                if (board.getShipAt(r, c) != null && board.getCell(r, c) == Cell.BLANK)
                    board.fire(r, c);
        assertTrue(board.allShipsSunk());
    }

    @Test
    public void testGetShips() {
        assertEquals(Board.SHIP_SIZES.length, board.getShips().size());
        assertThrows(UnsupportedOperationException.class, () -> board.getShips().clear());
    }

    @Test
    public void testTotalHits() {
        assertEquals(0, board.totalHits());
        board.fire(shipRow, shipCol);
        assertEquals(1, board.totalHits());
    }

    @Test
    public void testTotalMisses() {
        assertEquals(0, board.totalMisses());
        board.fire(emptyRow, emptyCol);
        assertEquals(1, board.totalMisses());
    }
}