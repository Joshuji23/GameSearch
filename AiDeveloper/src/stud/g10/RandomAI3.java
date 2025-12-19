package stud.g10;

import core.board.PieceColor;
import core.game.Game;
import core.game.Move;
import core.player.AI;
import java.util.Random;

public class RandomAI3 extends AI {
    private final Random rand = new Random();

    // 中心区域参数
    private static final int CENTER_START_ROW = 3;  // 'D'对应索引3
    private static final int CENTER_SIZE = 13;      // 中心区域大小
    private static final int MAX_CENTER_ATTEMPTS = 10; // 最大尝试次数
    private int centerAttempts = 0;  // 连续中心区域失败的尝试次数

    @Override
    public String name() {
        return "G10-Random3";
    }

    @Override
    public void playGame(Game game) {
        super.playGame(game);
        board = new G10Board("RandomAI3 Board");
        centerAttempts = 0;  // 重置尝试次数
    }

    @Override
    protected Move findNextMove(Move opponentMove) {
        // 同步对手落子
        if (opponentMove != null) {
            board.makeMove(opponentMove);
        }

        Move move;

        if (centerAttempts < MAX_CENTER_ATTEMPTS) {
            // 尝试在中心区域生成走法
            move = tryGenerateCenterMove();
            if (move != null) {
                centerAttempts = 0;  // 成功则重置计数
                board.makeMove(move);
                return move;
            } else {
                centerAttempts++;
            }
        }

        // 中心区域失败，扩大到整个棋盘
        move = generateFullBoardMove();
        board.makeMove(move);
        return move;
    }

    private Move tryGenerateCenterMove() {
        // 尝试有限次数在中心区域生成走法
        for (int attempt = 0; attempt < 50; attempt++) {
            // 在中心区域随机选择
            int row0 = CENTER_START_ROW + rand.nextInt(CENTER_SIZE);
            int col0 = CENTER_START_ROW + rand.nextInt(CENTER_SIZE);
            int row1 = CENTER_START_ROW + rand.nextInt(CENTER_SIZE);
            int col1 = CENTER_START_ROW + rand.nextInt(CENTER_SIZE);

            char c0 = (char) ('A' + col0);
            char r0 = (char) ('A' + row0);
            char c1 = (char) ('A' + col1);
            char r1 = (char) ('A' + row1);

            // 确保不是同一个点
            if (c0 == c1 && r0 == r1) {
                continue;
            }

            // 检查两个位置是否都为空
            if (board.get(c0, r0) == PieceColor.EMPTY &&
                    board.get(c1, r1) == PieceColor.EMPTY) {
                return new Move(c0, r0, c1, r1);
            }
        }

        return null;  // 中心区域未找到合法走法
    }

    private Move generateFullBoardMove() {
        int attempts = 0;

        while (true) {
            int index0 = rand.nextInt(361);
            int index1 = rand.nextInt(361);

            // 确保两个位置不同且为空
            if (index0 != index1 &&
                    board.get(index0) == PieceColor.EMPTY &&
                    board.get(index1) == PieceColor.EMPTY) {
                return new Move(index0, index1);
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
                    return new Move(i, j);
                }
            }
        }

        // 极端情况
        return new Move('J', 'K', 'K', 'J');
    }
}