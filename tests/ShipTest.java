import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {

    private Ship ship;

    @BeforeEach
    public void setUp() {
        ship = new Ship(3);
    }

    @Test
    public void testHitIncrementsHitCount() {
        ship.hit();
        assertEquals(1, ship.getHits());
    }

    @Test
    public void testHitMultipleTimes() {
        ship.hit();
        ship.hit();
        assertEquals(2, ship.getHits());
    }

    @Test
    public void testIsSunkReturnsFalseWhenNotFullyHit() {
        ship.hit();
        ship.hit();
        assertFalse(ship.isSunk());
    }

    @Test
    public void testIsSunkReturnsTrueWhenFullyHit() {
        ship.hit();
        ship.hit();
        ship.hit();
        assertTrue(ship.isSunk());
    }

    @Test
    public void testGetSizeReturnsConstructorValue() {
        assertEquals(3, ship.getSize());
    }

    @Test
    public void testGetHitsInitiallyZero() {
        assertEquals(0, ship.getHits());
    }

    @Test
    public void testToStringContainsSizeAndHits() {
        ship.hit();
        String s = ship.toString();
        assertTrue(s.contains("size=3"));
        assertTrue(s.contains("hits=1"));
    }

    @Test
    public void testToStringContainsSunkStatus() {
        ship.hit();
        ship.hit();
        ship.hit();
        assertTrue(ship.toString().contains("sunk=true"));
    }
}