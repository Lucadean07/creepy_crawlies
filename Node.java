public class Node {
    int col;
    int row;
    int g;
    int h;
    Node parent;

    // 1 tile in the a star search
    Node(int col, int row, int g, int h, Node parent) {
        this.col = col;
        this.row = row;
        this.g = g;
        this.h = h;
        this.parent = parent;
    }

    // total score - lowest gets checked first
    int f() {
        return g + h;
    }
}
