package stud.g10;

import core.board.PieceColor;
import core.game.Game;
import core.game.Move;
import core.player.AI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RandomAI3Shuffle extends AI {
    private final Random rand = new Random();
    private List<Move> centerMoves;
    private List<Move> fullBoardMoves;
    private int centerAttempts = 0;

    // 中心区域参数
    private static final int CENTER_START_ROW = 3;
    private static final int CENTER_SIZE = 13;
    private static final int MAX_CENTER_ATTEMPTS = 10;

    @Override
    public String name() {
        return "G10-Random3-Shuffle";
    }

    @Override
    public void playGame(Game game) {
        super.playGame(game);
        board = new G10Board("RandomAI3Shuffle Board");
        centerAttempts = 0;
        initializeMoves();
    }

    private void initializeMoves() {
        centerMoves = new ArrayList<>();
        fullBoardMoves = new ArrayList<>();

        // 生成中心区域所有可能的走法
        for (int r0 = 0; r0 < CENTER_SIZE; r0++) {
            for (int c0 = 0; c0 < CENTER_SIZE; c0++) {
                for (int r1 = 0; r1 < CENTER_SIZE; r1++) {
                    for (int c1 = 0; c1 < CENTER_SIZE; c1++) {
                        // 确保不是同一个点
                        if (r0 == r1 && c0 == c1) continue;

                        char col0 = (char) ('A' + CENTER_START_ROW + c0);
                        char row0 = (char) ('A' + CENTER_START_ROW + r0);
                        char col1 = (char) ('A' + CENTER_START_ROW + c1);
                        char row1 = (char) ('A' + CENTER_START_ROW + r1);

                        centerMoves.add(new Move(col0, row0, col1, row1));
                    }
                }
            }
        }

        // 生成全棋盘所有可能的走法（使用索引对避免重复）
        for (int i = 0; i < 361; i++) {
            for (int j = i + 1; j < 361; j++) {
                fullBoardMoves.add(new Move(i, j));
            }
        }
    }

    @Override
    protected Move findNextMove(Move opponentMove) {
        // 同步对手落子
        if (opponentMove != null) {
            board.makeMove(opponentMove);
        }

        Move move;

        if (centerAttempts < MAX_CENTER_ATTEMPTS) {
            // 洗牌中心区域走法
            Collections.shuffle(centerMoves, rand);

            // 尝试中心区域走法
            for (Move centerMove : centerMoves) {
                if (board.legalMove(centerMove)) {
                    centerAttempts = 0;  // 重置计数
                    board.makeMove(centerMove);
                    return centerMove;
                }
            }

            centerAttempts++;
        }

        // 中心区域失败，尝试全棋盘
        Collections.shuffle(fullBoardMoves, rand);

        for (Move fullMove : fullBoardMoves) {
            if (board.legalMove(fullMove)) {
                board.makeMove(fullMove);
                return fullMove;
            }
        }

        // 极端情况
        return findFallbackMove();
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