import java.text.Normalizer;

public class NameNormalizer {

    private NameNormalizer() { }

    public static String normalize(String s) {
        if (s == null) {
            return "";
        }

        String decomposed = Normalizer.normalize(s, Normalizer.Form.NFD);

        String noAccents = decomposed.replaceAll("\\p{M}", "");

        String lower = noAccents.toLowerCase();

        String lettersOnly = lower.replaceAll("[^a-z0-9 ]", " ");

        return lettersOnly.replaceAll("\\s+", " ").trim();
    }
}