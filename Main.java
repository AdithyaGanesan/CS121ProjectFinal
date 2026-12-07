import java.io.FileNotFoundException;

public class Main {
    //cashe file to prevent redundant lookups
    private static final String CACHE_FILE = "cache.dat";
    private static final String DEFAULT_QUESTIONS = "questions.txt";

    public static void main(String[] args) {
        String questionsFile = DEFAULT_QUESTIONS;
        if (args.length > 0) {
            questionsFile = args[0];
        }

        PlayerLookup lookup = new PlayerLookup(new WikidataClient(), new PageviewsClient());
        lookup.loadCache(CACHE_FILE);

        Game game = new Game(lookup, new PopularityScorer());
        try {
            game.loadQuestions(questionsFile);
        } catch (FileNotFoundException e) {
            System.out.println("Couldn't find " + questionsFile);
            return;
        }

        if (game.getQuestionCount() == 0) {
            System.out.println("No valid questions in " + questionsFile + ".");
            return;
        }

        game.play();
        lookup.saveCache(CACHE_FILE);
    }
}