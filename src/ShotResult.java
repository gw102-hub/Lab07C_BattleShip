public class ShotResult {
    public final boolean hit;
    public final boolean shipSunk;
    public final boolean won;
    public final boolean lost;
    public final boolean newStrike;
    public final int missStreak;
    public final int strikeCount;
    public final int totalHits;
    public final int totalMisses;

    public ShotResult(boolean hit, boolean shipSunk, boolean won, boolean lost,
                      boolean newStrike, int missStreak, int strikeCount,
                      int totalHits, int totalMisses) {
        this.hit         = hit;
        this.shipSunk    = shipSunk;
        this.won         = won;
        this.lost        = lost;
        this.newStrike   = newStrike;
        this.missStreak  = missStreak;
        this.strikeCount = strikeCount;
        this.totalHits   = totalHits;
        this.totalMisses = totalMisses;
    }
}