import java.util.*;

public class Main {
    static final int ROWS = 6, COLS = 7;
    static final int[] ORDER = {3, 2, 4, 1, 5, 0, 6};
    static final char[][] board = new char[ROWS][COLS];   // row 0 is the top
    static final Deque<int[]> history = new ArrayDeque<>();

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== CONNECT FOUR ===");
        System.out.print("1 = vs Computer, 2 = Two players: ");
        if (!in.hasNext()) return;
        boolean vsComputer = !in.next().equals("2");

        for (char[] row : board) Arrays.fill(row, '.');
        char player = 'X';
        print();

        while (true) {
            int col;
            if (vsComputer && player == 'O') {
                col = bestMove();
                System.out.println("Computer plays column " + (col + 1));
            } else {
                System.out.print("Player " + player + ", column 1-7 (u = undo, q = quit): ");
                if (!in.hasNext()) return;
                String s = in.next();
                if (s.equalsIgnoreCase("q")) return;
                if (s.equalsIgnoreCase("u")) {
                    int moves = vsComputer ? 2 : 1;
                    if (history.size() < moves) { System.out.println("Nothing to undo."); continue; }
                    for (int i = 0; i < moves; i++) {
                        int[] m = history.pop();
                        board[m[0]][m[1]] = '.';
                    }
                    if (!vsComputer) player = other(player);
                    print();
                    continue;
                }
                col = s.matches("[1-7]") ? s.charAt(0) - '1' : -1;
                if (col < 0 || freeRow(col) < 0) { System.out.println("Invalid move, try again."); continue; }
            }

            int row = freeRow(col);
            board[row][col] = player;
            history.push(new int[]{row, col});
            print();

            if (wins(player)) { System.out.println("Player " + player + " wins!"); return; }
            if (history.size() == ROWS * COLS) { System.out.println("It's a draw!"); return; }
            player = other(player);
        }
    }

    static char other(char p) { return p == 'X' ? 'O' : 'X'; }

    static void print() {
        System.out.println("\n 1 2 3 4 5 6 7");
        for (char[] row : board) {
            for (char c : row) System.out.print(" " + c);
            System.out.println();
        }
        System.out.println();
    }

    static int freeRow(int col) {
        for (int r = ROWS - 1; r >= 0; r--)
            if (board[r][col] == '.') return r;
        return -1;
    }

    static boolean wins(char p) {
        int[][] dirs = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                for (int[] d : dirs) {
                    int n = 0;
                    while (n < 4) {
                        int y = r + d[0] * n, x = c + d[1] * n;
                        if (y >= ROWS || x < 0 || x >= COLS || board[y][x] != p) break;
                        n++;
                    }
                    if (n == 4) return true;
                }
        return false;
    }

    // Computer player: minimax with alpha-beta pruning
    static int bestMove() {
        int best = -1, bestValue = Integer.MIN_VALUE;
        for (int c : ORDER) {
            int r = freeRow(c);
            if (r < 0) continue;
            board[r][c] = 'O';
            int v = minimax(5, Integer.MIN_VALUE, Integer.MAX_VALUE, false);
            board[r][c] = '.';
            if (v > bestValue) { bestValue = v; best = c; }
        }
        return best;
    }

    static int minimax(int depth, int alpha, int beta, boolean maximizing) {
        if (wins(maximizing ? 'X' : 'O'))   // the previous mover won
            return maximizing ? -1000 - depth : 1000 + depth;
        if (depth == 0) return 0;

        int value = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        boolean moved = false;
        for (int c : ORDER) {
            int r = freeRow(c);
            if (r < 0) continue;
            moved = true;
            board[r][c] = maximizing ? 'O' : 'X';
            int v = minimax(depth - 1, alpha, beta, !maximizing);
            board[r][c] = '.';
            if (maximizing) { value = Math.max(value, v); alpha = Math.max(alpha, v); }
            else { value = Math.min(value, v); beta = Math.min(beta, v); }
            if (alpha >= beta) break;
        }
        return moved ? value : 0;
    }
}
