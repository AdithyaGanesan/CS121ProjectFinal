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
        
    }
}