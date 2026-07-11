package com.paradox.game;

import java.util.HashMap;
import java.util.Map;

/** A static definition of one level: grid, start/goal, buttons, echo settings. */
public class Level {
    public char[][] grid;
    public int rows, cols;
    public Pt start, goal;
    public Map<Character, Pt> buttons = new HashMap<>();
    public int echoCount;
    public double delaySeconds;
    public String name;
    public String hint;

    public Level(String name, String hint, String[] rowsText, int echoCount, double delaySeconds) {
        this.name = name;
        this.hint = hint;
        this.echoCount = echoCount;
        this.delaySeconds = delaySeconds;
        this.rows = rowsText.length;
        this.cols = rowsText[0].length();
        this.grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            String row = rowsText[r];
            for (int c = 0; c < cols; c++) {
                char ch = row.charAt(c);
                grid[r][c] = ch;
                if (ch == 'S') {
                    start = new Pt(c, r);
                } else if (ch == 'G') {
                    goal = new Pt(c, r);
                } else if (ch >= '1' && ch <= '9') {
                    buttons.put(ch, new Pt(c, r));
                }
            }
        }
    }

    public boolean isWall(int c, int r) {
        if (c < 0 || r < 0 || c >= cols || r >= rows) return true;
        return grid[r][c] == '#';
    }

    public boolean isDoor(int c, int r) {
        char ch = grid[r][c];
        return ch >= 'A' && ch <= 'Z';
    }

    public char doorLetterAt(int c, int r) {
        return grid[r][c];
    }

    public char buttonIdForDoor(char doorLetter) {
        return (char) ('1' + (doorLetter - 'A'));
    }

    /** The three built-in levels, same design as the desktop version. */
    public static java.util.List<Level> buildLevels() {
        java.util.List<Level> levels = new java.util.ArrayList<>();

        levels.add(new Level(
                "Level 1 - Just Walk",
                "Reach the black square.",
                new String[]{
                        "#########",
                        "#S......#",
                        "#.......#",
                        "#.......#",
                        "#......G#",
                        "#########"
                },
                0, 0.0
        ));

        levels.add(new Level(
                "Level 2 - Meet Yourself",
                "After a delay a shadow repeats your past moves.",
                new String[]{
                        "##########",
                        "#S.......#",
                        "#........#",
                        "#........#",
                        "#........#",
                        "#.......G#",
                        "##########"
                },
                1, 2.0
        ));

        levels.add(new Level(
                "Level 3 - Hold The Door",
                "Stand on the button, pause, then leave.\nYour echo will hold it for you.",
                new String[]{
                        "###########",
                        "#S........#",
                        "#.#######.#",
                        "#.#.....#.#",
                        "#...1...#.#",
                        "#.#.....#.#",
                        "#.#######.#",
                        "#.........#",
                        "#####A#####",
                        "#####G#####",
                        "###########"
                },
                1, 3.0
        ));

        return levels;
    }
}
