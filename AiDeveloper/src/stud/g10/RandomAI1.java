package stud.g10;

import core.board.PieceColor;
import core.game.Game;
import core.game.Move;
import core.player.AI;
import java.util.Random;

public class RandomAI1 extends AI {
    private final Random rand = new Random();

    @Override
    public String name() {
        return "G10-Random1";
    }

    @Override
    public void playGame(Game game) {
        super.playGame(game);
        // 使用自定义棋盘
        board = new G10Board("RandomAI1 Board");
    }

    @Override
    protected Move findNextMove(Move opponentMove) {
        // 同步对手落子
        if (opponentMove != null) {
            board.makeMove(opponentMove);
        }

        int attempts = 0;
        while (true) {
            // 在整个棋盘随机选择两个位置
            int index1 = rand.nextInt(361);
            int index2 = rand.nextInt(361);

            // 确保两个位置不同且为空
            if (index1 != index2 &&
                    board.get(index1) == PieceColor.EMPTY &&
                    board.get(index2) == PieceColor.EMPTY) {

                Move move = new Move(index1, index2);

                // 应用自己的走法到棋盘
                board.makeMove(move);
                return move;
            }

            // 防止无限循环
            attempts++;
            if (attempts > 10000) {
                // 回退策略：找到任意一个合法走法
                return findFallbackMove();
            }
        }
    }

    private Move findFallbackMove() {
        // 遍历找到任意一个合法的走法
        for (int i = 0; i < 361; i++) {
            for (int j = i + 1; j < 361; j++) {
                if (board.get(i) == PieceColor.EMPTY &&
                        board.get(j) == PieceColor.EMPTY) {
                    Move move = new Move(i, j);
                    board.makeMove(move);
                    return move;
                }
            }
        }

        // 极端情况：几乎没有空位了
        return new Move('J', 'K', 'K', 'J');
    }
}