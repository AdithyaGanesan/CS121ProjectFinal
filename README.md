# CS121ProjectFinal

```mermaid
classDiagram
    class Game {
        -ArrayList~Question~ questions
        -HashSet~String~ usedAnswers
        -int score
        -PlayerLookup lookup
        -PopularityScorer scorer
        +loadQuestions(String file)
        +play()
    }

    class Question {
        <<abstract>>
        -String prompt
        -PlayerLookup lookup
        +check(String guess) Player
        +matches(Player p)* boolean
        +getPrompt() String
    }

    class TournamentQuestion {
        -String team
        -String competition
        -int season
        -ApiFootballClient api
        +matches(Player p) boolean
    }

    class CareerQuestion {
        -String nationality
        -String club
        -boolean retiredOnly
        +matches(Player p) boolean
    }

    class PlayerLookup {
        -HashMap~String, ArrayList~Player~~ cache
        -WikidataClient wikidata
        -PageviewsClient pageviews
        +search(String guess) ArrayList~Player~
        +saveCache(String file)
        +loadCache(String file)
    }

    class Player {
        -String name
        -String wikidataId
        -String wikiTitle
        -String nationality
        -ArrayList~String~ clubs
        -ArrayList~String~ aliases
        -boolean retired
        -long pageViews
        +playedFor(String club) boolean
    }

    class PopularityScorer {
        +pointsFor(Player p) int
        +tierFor(Player p) String
    }

    class ApiFootballClient {
        -String apiKey
        -HashMap~String, Integer~ leagueIds
        +scoredFor(Player p, String team, String competition, int season) boolean
    }

    class WikidataClient {
        +searchPlayers(String name) ArrayList~Player~
    }

    class PageviewsClient {
        +yearlyViews(String wikiTitle) long
    }

    class NameNormalizer {
        +normalize(String s)$ String
    }

    Game o-- Question : holds
    Game --> PlayerLookup
    Game --> PopularityScorer
    Question <|-- TournamentQuestion
    Question <|-- CareerQuestion
    Question --> PlayerLookup
    TournamentQuestion --> ApiFootballClient
    PlayerLookup o-- Player : caches
    PlayerLookup --> WikidataClient
    PlayerLookup --> PageviewsClient
    PlayerLookup --> NameNormalizer
```