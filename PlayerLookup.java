import java.util.ArrayList;
import java.util.HashMap;

public class PlayerLookup{
    private HashMap<String, ArrayList<Player>> map;

    public PlayerLookup(){
        map = new HashMap<>();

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
        ArrayList<Player> found = map.get(clean(guess));
        if(found == null){
            return new ArrayList<>();
        }
        return found;
    }

    private String clean(String s){
        return s.toLowerCase().trim();
    }
}
