import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Board {
    public static final int SIZE = 10;

    public static final int[] SHIP_SIZES = {5, 4, 3, 3, 2};

    private final Cell[][] grid;
    private final Ship[][] shipGrid;
    private final List<Ship> ships;
    private final Random random;

    public Board() {
        grid = new Cell[SIZE][SIZE];
        shipGrid = new Ship[SIZE][SIZE];
        ships = new ArrayList<>();
        random = new Random();
        reset();
    }

    public void reset() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                grid[r][c] = Cell.BLANK;
                shipGrid[r][c] = null;
            }
        ships.clear();
        placeAllShips();
    }

    private void placeAllShips() {
        for (int size : SHIP_SIZES) {
            Ship ship = new Ship(size);
            ships.add(ship);
            boolean placed = false;
            while (!placed) {
                boolean horizontal = random.nextBoolean();
                if (horizontal) {
                    placed = tryPlaceHorizontal(ship, size);
                } else {
                    placed = tryPlaceVertical(ship, size);
                }
            }
        }
    }

    private boolean tryPlaceHorizontal(Ship ship, int size) {
        int row = random.nextInt(SIZE);
        List<Integer> validCols = new ArrayList<>();
        for (int c = 0; c <= SIZE - size; c++) {
            boolean ok = true;
            for (int k = 0; k < size; k++) {
                if (shipGrid[row][c + k] != null) { ok = false; break; }
            }
            if (ok) validCols.add(c);
        }
        if (validCols.isEmpty()) return false;
        int startCol = validCols.get(random.nextInt(validCols.size()));
        for (int k = 0; k < size; k++) shipGrid[row][startCol + k] = ship;
        return true;
    }

    private boolean tryPlaceVertical(Ship ship, int size) {
        int col = random.nextInt(SIZE);
        List<Integer> validRows = new ArrayList<>();
        for (int r = 0; r <= SIZE - size; r++) {
            boolean ok = true;
            for (int k = 0; k < size; k++) {
                if (shipGrid[r + k][col] != null) { ok = false; break; }
            }
            if (ok) validRows.add(r);
        }
        if (validRows.isEmpty()) return false;
        int startRow = validRows.get(random.nextInt(validRows.size()));
        for (int k = 0; k < size; k++) shipGrid[startRow + k][col] = ship;
        return true;
    }

    public Cell fire(int row, int col) {
        if (grid[row][col] != Cell.BLANK)
            throw new IllegalArgumentException("Cell already fired upon.");
        Ship ship = shipGrid[row][col];
        if (ship != null) {
            ship.hit();
            grid[row][col] = Cell.HIT;
        } else {
            grid[row][col] = Cell.MISS;
        }
        return grid[row][col];
    }

    public Ship getShipAt(int row, int col) {
        return shipGrid[row][col];
    }

    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    public boolean allShipsSunk() {
        for (Ship s : ships) if (!s.isSunk()) return false;
        return true;
    }

    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    public int totalHits() {
        int count = 0;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (grid[r][c] == Cell.HIT) count++;
        return count;
    }

    public int totalMisses() {
        int count = 0;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (grid[r][c] == Cell.MISS) count++;
        return count;
    }
}