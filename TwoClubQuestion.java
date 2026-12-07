public class TwoClubQuestion extends Question{
    private String clubA;
    private String clubB;

    public TwoClubQuestion(String clubA, String clubB, PlayerLookup lookup) {
        super("Name a player who played for both " + clubA + " and " + clubB + ".", lookup);
        this.clubA = clubA;
        this.clubB = clubB;
    }

    @Override
    public boolean matches(Player p) {
        return p.playedFor(clubA) && p.playedFor(clubB);
    }

    public String getClubA() { return clubA; }
    public String getClubB() { return clubB; }
}