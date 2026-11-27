package creepycrawlies.ai;

public class Node {
    private final int col;
    private final int row;
    private final int g;
    private final int h;
    private final Node parent;

    // 1 tile in the a star search
    public Node(int col, int row, int g, int h, Node parent) {
        this.col = col;
        this.row = row;
        this.g = g;
        this.h = h;
        this.parent = parent;
    }

    // total score - lowest gets checked first
    public int f() {
        return g + h;
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    public int getG() {
        return g;
    }

    public Node getParent() {
        return parent;
    }
}
