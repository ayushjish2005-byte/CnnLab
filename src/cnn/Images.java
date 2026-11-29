package cnn;

/** Built-in 12x12 pixel images ('#' = dark pixel). */
public final class Images {
    private Images() { }

    public static final int SIZE = 12;
    public static final String[] NAMES = {"Cat", "Box", "Cross"};

    private static final String[][] DATA = {
        {"#..........#", "##........##", "#.#......#.#", "#..######..#", "#..........#", "#..##..##..#",
         "#..##..##..#", "#....##....#", "#..#.##.#..#", "#...####...#", "#..........#", "############"},
        {"............", ".##########.", ".#........#.", ".#........#.", ".#........#.", ".#........#.",
         ".#........#.", ".#........#.", ".#........#.", ".#........#.", ".##########.", "............"},
        {"............", ".....##.....", ".....##.....", ".....##.....", ".....##.....", ".##########.",
         ".##########.", ".....##.....", ".....##.....", ".....##.....", ".....##.....", "............"}
    };

    /** Returns a fresh copy, so callers may modify it freely. */
    public static int[][] get(int index) {
        int[][] p = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                p[i][j] = DATA[index][i].charAt(j) == '#' ? 1 : 0;
        return p;
    }
}
