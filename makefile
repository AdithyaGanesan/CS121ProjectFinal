CP = .:gson-2.11.0.jar

NameNormalizer.class: NameNormalizer.java
	javac NameNormalizer.java

Player.class: Player.java NameNormalizer.class
	javac Player.java

WikidataClient.class: WikidataClient.java Player.class gson-2.11.0.jar
	javac -cp $(CP) WikidataClient.java

PageviewsClient.class: PageviewsClient.java gson-2.11.0.jar
	javac -cp $(CP) PageviewsClient.java

PlayerLookup.class: PlayerLookup.java Player.class NameNormalizer.class WikidataClient.class PageviewsClient.class
	javac -cp $(CP) PlayerLookup.java

Question.class: Question.java Player.class PlayerLookup.class
	javac -cp $(CP) Question.java

CareerQuestion.class: CareerQuestion.java Question.class Player.class NameNormalizer.class
	javac -cp $(CP) CareerQuestion.java

TwoClubQuestion.class: TwoClubQuestion.java Question.class Player.class
	javac -cp $(CP) TwoClubQuestion.java

PopularityScorer.class: PopularityScorer.java Player.class
	javac PopularityScorer.java

Game.class: Game.java Question.class CareerQuestion.class TwoClubQuestion.class PlayerLookup.class PopularityScorer.class Player.class
	javac -cp $(CP) Game.java

Main.class: Main.java Game.class PlayerLookup.class WikidataClient.class PageviewsClient.class PopularityScorer.class
	javac -cp $(CP) Main.java

gson-2.11.0.jar:
	curl -L -o gson-2.11.0.jar https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar

run: Main.class
	java -cp $(CP) Main

clean:
	rm *.class

debug: Main.class
	jdb -classpath $(CP) Main