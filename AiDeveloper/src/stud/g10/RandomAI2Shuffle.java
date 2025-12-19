package stud.g10;

import core.board.PieceColor;
import core.game.Game;
import core.game.Move;
import core.player.AI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RandomAI2Shuffle extends AI {
    private final Random rand = new Random();
    private List<Integer> firstStonePositions;

    // 相邻的8个方向
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public String name() {
        return "G10-Random2-Shuffle";
    }

    @Override
    public void playGame(Game game) {
        super.playGame(game);
        board = new G10Board("RandomAI2Shuffle Board");
        initializeFirstStonePositions();
    }

    private void initializeFirstStonePositions() {
        firstStonePositions = new ArrayList<>();
        for (int i = 0; i < 361; i++) {
            firstStonePositions.add(i);
        }
    }

    @Override
    protected Move findNextMove(Move opponentMove) {
        // 同步对手落子
        if (opponentMove != null) {
            board.makeMove(opponentMove);
        }

        // 洗牌第一个子位置
        Collections.shuffle(firstStonePositions, rand);

        // 尝试每个第一个子位置
        for (int index0 : firstStonePositions) {
            if (board.get(index0) == PieceColor.EMPTY) {
                char c0 = (char) ('A' + index0 % 19);
                char r0 = (char) ('A' + index0 / 19);

                // 找到第二个子
                Move move = findSecondStone(c0, r0);
                board.makeMove(move);
                return move;
            }
        }

        // 如果没有空位，使用回退策略
        return findFallbackMove();
    }

    private Move findSecondStone(char c0, char r0) {
        // 收集相邻的空位
        List<Integer> neighborIndices = new ArrayList<>();

        for (int[] dir : DIRECTIONS) {
            char c1 = (char) (c0 + dir[0]);
            char r1 = (char) (r0 + dir[1]);

            if (Move.validSquare(c1, r1) && board.get(c1, r1) == PieceColor.EMPTY) {
                neighborIndices.add(Move.index(c1, r1));
            }
        }

        // 如果有相邻空位，随机选一个
        if (!neighborIndices.isEmpty()) {
            Collections.shuffle(neighborIndices, rand);
            int index1 = neighborIndices.get(0);
            return new Move(Move.index(c0, r0), index1);
        }

        // 没有相邻空位，在所有空位中随机选第二个子
        return findRandomSecondStone(Move.index(c0, r0));
    }

    private Move findRandomSecondStone(int index0) {
        List<Integer> emptyIndices = new ArrayList<>();

        // 收集所有空位（除了第一个子位置）
        for (int i = 0; i < 361; i++) {
            if (i != index0 && board.get(i) == PieceColor.EMPTY) {
                emptyIndices.add(i);
            }
        }

        if (!emptyIndices.isEmpty()) {
            Collections.shuffle(emptyIndices, rand);
            int index1 = emptyIndices.get(0);
            return new Move(index0, index1);
        }

        // 极端情况
        return new Move('J', 'K', 'K', 'J');
    }

    private Move findFallbackMove() {
        // 找到任意一个合法的走法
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
        return new Move('J', 'K', 'K', 'J');
    }
}