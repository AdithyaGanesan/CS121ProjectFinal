import java.io.*;
import java.util.*;

public class Game{
    private static final int QUESTIONS_PER_GAME = 7;

    private ArrayList<Question> questions;
    private HashSet<String> usedAnswers;
    private int score;
    private PlayerLookup lookup;
    private PopularityScorer scorer;

    public Game(PlayerLookup lookup, PopularityScorer scorer) {
        this.lookup = lookup;
        this.scorer = scorer;
        questions = new ArrayList<>();
        usedAnswers = new HashSet<>();
        score = 0;
    }

    public void loadQuestions(String fileName) throws FileNotFoundException{
        Scanner file = new Scanner(new File(fileName));
        while(file.hasNextLine()){
            String line = file.nextLine().trim();
            if(line.isEmpty() || line.startsWith("#")){
                continue; //next iteration
            }

            String[] parts = line.split("\\|");
            for (int i = 0; i < parts.length; i++) {
                parts[i] = parts[i].trim();
            }
            String type = parts[0].toUpperCase();
            if(type.equals("TWOCLUB") && (parts.length == 3)){
                questions.add(new TwoClubQuestion(parts[1], parts[2], lookup));
            } else if(type.equals("CAREER") && parts.length >= 3){
                boolean retiredOnly = false;
                if (parts.length == 4 && parts[3].equalsIgnoreCase("retired")) {
                    retiredOnly = true;
                }
                questions.add(new CareerQuestion(parts[1], parts[2], retiredOnly, lookup));
            } else{
                //bad line
            }
        }
        file.close();
    }

    public void play() {
        Scanner input = new Scanner(System.in);

        Collections.shuffle(questions);
        int total = QUESTIONS_PER_GAME; 

        System.out.println("=== NIL-NILLION ===");
        System.out.println("Name a player who fits. The more obscure, the more points.");
        System.out.println();

        for (int i = 0; i < total; i++) {
            Question q = questions.get(i);
            System.out.println("Question " + (i + 1) + " of " + total);
            System.out.println(q.getPrompt());
            System.out.print("> ");
            String guess = input.nextLine();
            System.out.println(evaluate(q, guess));
            System.out.println();
        }

        System.out.println("Final score: " + score);
    }

    private String evaluate(Question q, String guess) {
        if (guess.trim().isEmpty()) {
            return "No answer. (+0)";
        }

        Player p = q.check(guess);
        if (p == null) {
            if (lookup.search(guess).isEmpty()) {
                return "Not accepted - couldn't find a player called \"" + guess.trim() + "\". (+0)";
            }
            return "Not accepted - that player doesn't fit. (+0)";
        }

        if (usedAnswers.contains(p.getWikidataId())) {
            return "Already used " + p.getName() + " this game. (+0)";
        }
        usedAnswers.add(p.getWikidataId());

        lookup.fillPageViews(p);         
        int points = scorer.pointsFor(p);
        score += points;
        return "Correct! " + p.getName() + " - Tier: " + scorer.tierFor(p) + " (+" + points + ")";
    }

    public int getScore() { return score; }
    public int getQuestionCount() { return questions.size(); }
}