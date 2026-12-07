public class CareerQuestion extends Question{
    private String nationality;
    private String club;
    private boolean retiredOnly;

     public CareerQuestion(String nationality, String club, boolean retiredOnly, PlayerLookup lookup) {
        super(buildPrompt(nationality, club, retiredOnly), lookup);
        this.nationality = nationality;
        this.club = club;
        this.retiredOnly = retiredOnly;
    }

    private static String buildPrompt(String nationality, String club, boolean retiredOnly){
        String retiredWord = "";
        if (retiredOnly) {
            retiredWord = "retired ";
        }
        return "Name a " + retiredWord + "player from " + nationality + " who played for " + club + ".";
    }

    @Override
    public boolean matches(Player p) {
        boolean rightCountry = p.getNationality().equalsIgnoreCase(nationality);
        boolean rightClub = p.playedFor(club);
        boolean retiredCheck = (!retiredOnly) || p.isRetired();
        return rightCountry && rightClub && retiredCheck;
    }

    public String getNationality() { return nationality; }
    public String getClub() { return club; }
    public boolean isRetiredOnly() { return retiredOnly; }
}