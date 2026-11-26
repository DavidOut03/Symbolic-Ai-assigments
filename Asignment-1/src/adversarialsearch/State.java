package adversarialsearch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;




public class State {

    // board[height][width]
    char[][] board;
    int[] agentX;
    int[] agentY;
    char[] agentIcons;
    int[] score;
    int turn;
    int food;

    private Vector<String> moves;

    public State() {}
    public State(String path) {
        this.read(path);
    }

    public State(char[][] board, int[] agentX, int[] agentY, char[] agentIcons, int[] score, int turn, int food, Vector<String> moves) {
        this.board = board;
        this.agentX = agentX;
        this.agentY = agentY;
        this.agentIcons = agentIcons;
        this.score = score;
        this.turn = turn;
        this.food = food;
        this.moves = moves;
    }

    public Vector<String> legalMoves(int agent) {
        Vector<String> legalMoves = new Vector<>();

        int x = agentX[agent];
        int y = agentY[agent];

        if (y - 1 >= 0 && at(x, y - 1) != Constants.Icons.wall)
            legalMoves.add(Constants.Moves.up);

        if (x + 1 < getWidth() && at(x + 1, y) != Constants.Icons.wall)
            legalMoves.add(Constants.Moves.right);

        if (y + 1 < getHeight() && at(x, y + 1) != Constants.Icons.wall)
            legalMoves.add(Constants.Moves.down);

        if (x - 1 >= 0 && at(x - 1, y) != Constants.Icons.wall)
            legalMoves.add(Constants.Moves.left);

        if (at(x, y) == Constants.Icons.food)
            legalMoves.add(Constants.Moves.eat);

        if (at(x, y) == Constants.Icons.empty)
            legalMoves.add(Constants.Moves.block);

        return legalMoves;
    }

    public Vector<String> legalMoves() {
        return legalMoves(this.turn);
    }

    public void execute(String action) {
        if (!legalMoves(this.turn).contains(action))
            return;

        int x = agentX[this.turn];
        int y = agentY[this.turn];

        switch (action) {
            case Constants.Moves.up    -> this.setAgentPosition(this.turn, x, y - 1);
            case Constants.Moves.right -> setAgentPosition(this.turn, x + 1, y);
            case Constants.Moves.down  -> setAgentPosition(this.turn, x, y + 1);
            case Constants.Moves.left  -> setAgentPosition(this.turn, x - 1, y);
            case Constants.Moves.eat   -> eat(this.turn);
            case Constants.Moves.block -> block(this.turn);
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        }

        this.moves.add(action);
        this.turn = (this.turn + 1) % getTotalAgents();
    }

    public boolean isLeaf() {
        if(food == 0) return true;

        for (int i = 0; i < this.agentX.length; i++) {
            if(this.legalMoves(i).isEmpty())
                return true;
        }

        return false;
    }

    public double value(int agent) {
        boolean selfStuck = legalMoves(agent).isEmpty();
        boolean otherStuck = false;

        if(!isLeaf())
            return 0;

        for (int i = 0; i < getTotalAgents(); i++) {
            if (i != agent && legalMoves(i).isEmpty()) {
                otherStuck = true;
                break;
            }
        }

        if (selfStuck && otherStuck) return 0;
        if (otherStuck) return 1;
        if (selfStuck) return -1;

        int best = Integer.MIN_VALUE;
        for (int i = 0; i < getTotalAgents(); i++) {
            if (i != agent) best = Math.max(best, score[i]);
        }

        if (score[agent] > best) return 1;
        if (score[agent] < best) return -1;
        return 0;
    }



    //region Helpers

    private Map<Character, List<int[]>> getLocations() {
        Map<Character, List<int[]>> locations = new HashMap<>();

        for (int y = 0; y < getHeight(); y++) {
            for (int x = 0; x < getWidth(); x++) {
                char c = at(x, y);
                locations.computeIfAbsent(c, k -> new ArrayList<>()).add(new int[]{x, y});
            }
        }

        return locations;
    }

    private char at(int x, int y) {
        return this.board[y][x];
    }

    private void set(int x, int y, char c) {
        board[y][x] = c;
    }

    private void eat(int agent) {
        int x = agentX[agent];
        int y = agentY[agent];

        if(at(x, y) != Constants.Icons.food)
            return;

        this.set(x, y, Constants.Icons.empty);
        this.score[agent]++;
        this.food--;
    }

    private void block(int agent) {
        int x = agentX[agent];
        int y = agentY[agent];

        if(at(x, y) != Constants.Icons.empty)
            return;

        this.set(x, y, Constants.Icons.wall);
    }

    private void setAgentPosition(int agent, int x, int y) {
        this.agentX[agent] = x;
        this.agentY[agent] = y;
    }

    private int getWidth() {
        return this.board[0].length;
    }

    private int getHeight() {
        return this.board.length;
    }

    private int getTotalAgents() {
        return Math.max(this.agentX.length, this.agentY.length);
    }

    //endregion

    public void read(String file)  {
        try {
            String[] lines = Files.readAllLines(Path.of(file)).toArray(String[]::new);

            String[] widthHeight = lines[0].split(" ");
            int width = Integer.parseInt(widthHeight[0]);
            int height = Integer.parseInt(widthHeight[1]);

            char[][] board = new char[height][width];
            List<Integer> agentX = new ArrayList<>();
            List<Integer> agentY = new ArrayList<>();
            List<Character> agentIcons = new ArrayList<>();
            int availableFood = 0;

            for (int y = 0; y < height; y++) {
                char[] xChars = lines[y + 1].toCharArray();

                for (int x = 0; x < xChars.length; x++) {
                    char xChar = xChars[x];

                    if (Character.isLetter(xChar)) {
                        agentX.add(x);
                        agentY.add(y);
                        agentIcons.add((xChar));
                        xChars[x] = Constants.Icons.empty;
                        continue;
                    }

                    if (xChar == Constants.Icons.food)
                        availableFood++;
                }

                board[y] = xChars;
            }


            this.board = board;
            this.agentX = agentX.stream().mapToInt(i -> i).toArray();
            this.agentY = agentY.stream().mapToInt(i -> i).toArray();
            this.agentIcons = agentIcons.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining())
                    .toCharArray();
            this.score = new int[this.getTotalAgents()];
            this.turn = 0;
            this.food = availableFood;
            this.moves = new Vector<>();

        } catch (IOException ex) {
            System.out.println("Error while loading file " + file + " \n" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public State copy() {
        char[][] newBoard = new char[board.length][];
        for (int i = 0; i < board.length; i++) {
            newBoard[i] = board[i].clone();
        }

        return new State(
                newBoard,
                agentX.clone(),
                agentY.clone(),
                agentIcons.clone(),
                score.clone(),
                turn,
                food,
                new Vector<>(moves)
        );
    }

    //region toString
    @Override
    public String toString() {
        StringBuilder string = new StringBuilder();

        string.append(formatValue("Height", getHeight()));
        string.append(formatValue("Width", getWidth()));
        string.append(formatValue("Food", food));

        string.append("\n");
        string.append(formatValue("Agents", String.format("(%s)", getTotalAgents())));
        string.append(formatValue("Turn", agentIcons[turn]));
        for (int i = 0; i < getTotalAgents(); i++) {
            string.append(formatValue(
                    "  Agent",
                    String.format("%s (%s,%s) score=%s", agentIcons[i], agentX[i], agentY[i], score[i])));
        }

        String border = "+" + "-".repeat(getWidth() + 2) + "+\n";

        string.append("\n");
        string.append(formatValue("Board", ""));
        string.append(border);
        for (int y = 0; y < getHeight(); y++) {
            string.append("| ");
            for (int x = 0; x < getWidth(); x++) {
                string.append(renderCell(x, y));
            }
            string.append(" |\n");
        }
        string.append(border);

        return string.toString();
    }

    private char renderCell(int x, int y) {
        char shown = at(x, y);
        int agentsHere = 0;

        for (int i = 0; i < getTotalAgents(); i++) {
            if (agentX[i] == x && agentY[i] == y) {
                agentsHere++;
                shown = agentIcons[i];
            }
        }

        return agentsHere > 1 ? Constants.Icons.multiple : shown;
    }


    private String formatValue(String name, Object value) {
        return String.format("%s: %s %n", name, value);
    }

    //endregion

    public static class Constants {

        public static class Moves {

            public static final String up = "up";
            public static final String right = "right";
            public static final String down = "down";
            public static final String left = "left";
            public static final String eat = "eat";
            public static final String block = "block";

        }

        public static class Icons {
            public static final char wall = '#';
            public static final char food = '*';
            public static final char empty = ' ';
            public static final char multiple = '@';
        }

    }

}



