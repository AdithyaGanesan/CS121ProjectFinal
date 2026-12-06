import java.io.Serializable;
import java.util.ArrayList;

public class Player implements Serializable{
    private static final long serialVersionUTD = 1L;

    private String name;
    private String wikidataId;
    private String wikipediaTitle;
    private String nationality;

    private ArrayList<String> clubs;
    private ArrayList<String> aliases;

    private boolean retired;
    private long yearlyPageViews;


    public Player(String name, String wikidataId, String wikipediaTitle, String nationality, boolean retired, long yearlyPageViews){
        this.name = name;
        this.wikidataId = wikidataId;
        this.wikipediaTitle = wikipediaTitle;
        this.nationality = nationality;
        this.retired = retired;
        this.yearlyPageViews = yearlyPageViews;

        this.clubs = new ArrayList<>();
        this.aliases = new ArrayList<>();
    }

    public void addClub(String club){
        clubs.add(club);
    }
    public void addAlias(String alias){
        aliases.add(alias);
    }
    public boolean playedFor(String club){
        for (String c : clubs){
            if(c.equalsIgnoreCase(club.trim())){
                return true;
            }
        }
        return false;
    }

    public String getName() { return name; }
    public String getWikidataId() { return wikidataId; }
    public String getWikipediaTitle() { return wikipediaTitle; }
    public String getNationality() { return nationality; }
    public ArrayList<String> getClubs() { return new ArrayList<>(clubs); }     // copy, so callers can't modify the list
    public ArrayList<String> getAliases() { return new ArrayList<>(aliases); }
    public boolean isRetired() { return retired; }
    public long getYearlyPageViews() { return yearlyPageViews; }

    public void setRetired(boolean retired) { this.retired = retired; }
    public void setYearlyPageViews(long views) { this.yearlyPageViews = views; }

    @Override
    public String toString() {
        return name + " (" + nationality + ", " + wikidataId + ")";
    }
}