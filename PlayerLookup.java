import java.util.ArrayList;
import java.util.HashMap;
import java.io.*;

public class PlayerLookup{
    private HashMap<String, ArrayList<Player>> map;
    private WikidataClient wikidata;
    private PageviewsClient pageviews;

    public PlayerLookup(WikidataClient wikidata, PageviewsClient pageviews){
        map = new HashMap<>();
        this.wikidata = wikidata;
        this.pageviews = pageviews;
    }

    public void fillPageViews(Player p) {
    if (p.getYearlyPageViews() < 0) {
        p.setYearlyPageViews(pageviews.yearlyViews(p.getWikipediaTitle()));
    }
}
    public void addPlayer(Player p){
        addKey(p.getName(), p);
        for (String alias : p.getAliases()) {
            addKey(alias, p);
        }
    }

    public void addKey(String name, Player p){
        String key = clean(name);
        ArrayList<Player> list = map.get(key);
        if(list == null){
            list = new ArrayList<>();
            map.put(key,list);
        }
        if(!list.contains(p)){
            list.add(p);
        }
    }
    public ArrayList<Player> search(String guess){
        String key = clean(guess);
        ArrayList<Player> found = map.get(key);

        if (found == null) {
            found = wikidata.searchPlayers(guess);
            if (found == null) {
                return new ArrayList<>();       
            }
            map.put(key, found);              
            for (Player p : found) {
                addPlayer(p);                   
            }
        }
        return found;
    }

  
    public void saveCache(String fileName) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(map);
        } catch (IOException e) {
            System.out.println("(Couldn't save cache: " + e.getMessage() + ")");
        }
    }

    @SuppressWarnings("unchecked")
    public void loadCache(String fileName) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            map = (HashMap<String, ArrayList<Player>>) in.readObject();
        } catch (FileNotFoundException e) {
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("(Cache file unreadable, starting fresh: " + e.getMessage() + ")");
        }
    }

    private String clean(String s) {
    return NameNormalizer.normalize(s);
    }
}
