import java.util.ArrayList;

public abstract class Question{
    private String prompt;
    private PlayerLookup lookup;

    public Question(String prompt, PlayerLookup lookup){
        this.prompt = prompt;
        this.lookup = lookup;
    }

    public abstract boolean matches(Player p);

    public Player check(String guess){
        ArrayList<Player> candidates = lookup.search(guess);
        for(Player p : candidates){
            if(matches(p)){
                return p;
            }
        }
        return null;
    }
    public String getPrompt(){
        return prompt;
    }
}