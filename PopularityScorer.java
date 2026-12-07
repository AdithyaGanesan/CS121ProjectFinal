public class PopularityScorer {
    private static final long HOUSEHOLD_CUTOFF = 1000000;
    private static final long WELL_KNOWN_CUTOFF = 200000;
    private static final long DEEP_CUT_CUTOFF = 25000;

    public int pointsFor(Player p) {
        long views = p.getYearlyPageViews();
        if (views < 0) {
            return 10;
        } else if (views >= HOUSEHOLD_CUTOFF) {
            return 10;
        } else if (views >= WELL_KNOWN_CUTOFF) {
            return 30;
        } else if (views >= DEEP_CUT_CUTOFF) {
            return 70;
        } else {
            return 100;
        }
    }

    public String tierFor(Player p) {
        long views = p.getYearlyPageViews();
        if (views < 0) {
            return "Unknown (views unavailable)";
        } else if (views >= HOUSEHOLD_CUTOFF) {
            return "Household name";
        } else if (views >= WELL_KNOWN_CUTOFF) {
            return "Well known";
        } else if (views >= DEEP_CUT_CUTOFF) {
            return "Deep cut";
        } else {
            return "Ball knowledge";
        }
    }
}