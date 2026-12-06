public class Main {
    public static void main(String[] args) {
        PlayerLookup lookup = new PlayerLookup();

        Player zagadou = new Player("Dan-Axel Zagadou", "TEST-1", "Dan-Axel_Zagadou", "France", false, 30000);
        zagadou.addClub("Borussia Dortmund");
        zagadou.addAlias("Zagadou");
        lookup.addPlayer(zagadou);

        Player kehl = new Player("Sebastian Kehl", "TEST-2", "Sebastian_Kehl", "Germany", true, 60000);
        kehl.addClub("Borussia Dortmund");
        kehl.addAlias("Kehl");
        lookup.addPlayer(kehl);

        Question q = new CareerQuestion("France", "Borussia Dortmund", false, lookup);
        System.out.println(q.getPrompt());
        System.out.println("zagadou -> " + q.check("zagadou"));   
        System.out.println("kehl    -> " + q.check("kehl"));      
        System.out.println("messi   -> " + q.check("messi"));     

        Question retired = new CareerQuestion("France", "Borussia Dortmund", true, lookup);
        System.out.println("zagadou (retired q) -> " + retired.check("zagadou"));  // null: not retired
    }
}