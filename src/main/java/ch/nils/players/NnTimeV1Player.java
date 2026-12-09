package ch.nils.players;

import ch.nils.nn.BoardAsNumber;
import ch.nils.nn.NeuralNetwork;
import ch.nils.tools.Bewertung;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class NnTimeV1Player extends Player {
    private final int time;
    NeuralNetwork nn;
    public NnTimeV1Player(int time, File neuralnetwork) {
        this.time = time;
        Random rand = new Random();
        this.seed = rand.nextLong();
        this.random = new Random(seed);
        this.nn = new NeuralNetwork(neuralnetwork);
    }

    private long wieVieleHelfer = 0;
    private Random random;

    public NnTimeV1Player(long seed, int time) {
        this.seed = seed;
        this.time = time;
        this.random = new Random(seed);
    }

    record zugMitWertung(Move zug, int bewertung) {
    }

    private long seed;


    @Override
    public Move chooseMove(Board board) {
        if (time / 10 == 0) {
            return bestMoveInTime(board, 1);
        }
        long startTime = System.currentTimeMillis();
        int i = 0;
        List<Move> zuege = new ArrayList<Move>();
        while (System.currentTimeMillis() - startTime < time / 10) {
            i++;
            zuege.add(bestMoveInTime(board, i));
        }
        return zuege.getLast();
    }


    public Move bestMoveInTime(Board board, int deepness) {
        List<zugMitWertung> zuege = new ArrayList<zugMitWertung>();
        Move[] tempMoves = board.legalMoves().toArray(new Move[0]);
        for (int i = 0; i < tempMoves.length; i++) {
            zuege.add(new zugMitWertung(tempMoves[i], 0));
        }

        for (int i = 0; i < zuege.size(); i++) {
            board.doMove(zuege.get(i).zug);
            zuege.set(i, new zugMitWertung(zuege.get(i).zug, -meinehelfer(board, deepness - 1, -1000000, 1000000)));
            board.undoMove();
        }
        zuege.sort(Comparator.comparingInt(zugMitWertung::bewertung).reversed());
        int i = 0;
        while (i < zuege.size() && zuege.getFirst().bewertung == zuege.get(i).bewertung) {
            i++;
        }
        return zuege.get(random.nextInt(0, i)).zug;

    }

    private int meinehelfer(Board board, int deepness, int untergrenze, int obergrenze) {
        //System.out.println(board);
        wieVieleHelfer++;
        if (deepness == 0) {
            return meinhelferSobaldDeepnessErreicht(board, untergrenze, obergrenze);
        }
        if (board.isMated()) {
            return -100000;
        }
        if (board.isDraw()) {
            return 0;
        }
        Move[] tempMoves = board.legalMoves().toArray(new Move[0]);
        List<zugMitWertung> zuege = new ArrayList<zugMitWertung>();
        for (int i = 0; i < tempMoves.length; i++) {
            zuege.add(new zugMitWertung(tempMoves[i], -1000000000));
        }
        for (int i = 0; i < zuege.size(); i++) {
            zuege.set(i, new zugMitWertung(zuege.get(i).zug, Bewertung.valueOfEndField(board, zuege.get(i).zug)));
        }
        zuege.sort(Comparator.comparingInt(zugMitWertung::bewertung).reversed());
        for (int i = 0; i < zuege.size(); i++) {
            zuege.set(i, new zugMitWertung(zuege.get(i).zug, -10000000));
        }
        for (int i = 0; i < zuege.size(); i++) {
            board.doMove(zuege.get(i).zug);
            zuege.set(i, new zugMitWertung(zuege.get(i).zug, -meinehelfer(board, deepness - 1, -obergrenze, -untergrenze)));
            board.undoMove();
            if (untergrenze < zuege.get(i).bewertung) {
                untergrenze = zuege.get(i).bewertung;
            }
            if (obergrenze <= untergrenze) {
                break;
            }
        }
        int besterZug = -100000000;
        for (int i = 0; i < zuege.size(); i++) {
            if (besterZug < zuege.get(i).bewertung) {
                besterZug = zuege.get(i).bewertung;
            }
        }
        return besterZug;
    }

    private int meinhelferSobaldDeepnessErreicht(Board board, int untergrenze, int obergrenze) {
        //System.out.println(board);
        wieVieleHelfer++;
        List<zugMitWertung> zuegeDieFressen = new ArrayList<zugMitWertung>();
        Move[] tempMoves = board.legalMoves().toArray(new Move[0]);
        for (int i = 0; i < tempMoves.length; i++) {
            if (Bewertung.valueOfEndField(board, tempMoves[i]) != 0) {
                zuegeDieFressen.add(new zugMitWertung(tempMoves[i], Bewertung.valueOfEndField(board, tempMoves[i])));
            }
        }
        if (zuegeDieFressen.isEmpty()) {
            if(board.getSideToMove() == Side.WHITE){
                return (int) ((nn.vorwertsRechnen(BoardAsNumber.boardAsNumber(board))[0]  - 0.5) * 2000);
            }else{
                return (int) -((nn.vorwertsRechnen(BoardAsNumber.boardAsNumber(board))[0]  - 0.5) * 2000);
            }
        }
        zuegeDieFressen.sort(Comparator.comparingInt(zugMitWertung::bewertung).reversed());
        for (int i = 0; i < zuegeDieFressen.size(); i++) {
            zuegeDieFressen.set(i, new zugMitWertung(zuegeDieFressen.get(i).zug, -10000000));
        }
        int baseline = Bewertung.material(board, board.getSideToMove());
        if(board.getSideToMove() == Side.WHITE){
            baseline = (int) ((nn.vorwertsRechnen(BoardAsNumber.boardAsNumber(board))[0]  - 0.5) * 2000);
        }else{
            baseline = -(int) ((nn.vorwertsRechnen(BoardAsNumber.boardAsNumber(board))[0]  - 0.5) * 2000);
        }

        if (baseline >= obergrenze) {
            return baseline;
        }
        if (baseline > untergrenze) {
            untergrenze = baseline;
        }
        for (int i = 0; i < zuegeDieFressen.size(); i++) {
            board.doMove(zuegeDieFressen.get(i).zug);
            zuegeDieFressen.set(i, new zugMitWertung(zuegeDieFressen.get(i).zug, -meinhelferSobaldDeepnessErreicht(board, -obergrenze, -untergrenze)));
            board.undoMove();
            if (untergrenze < zuegeDieFressen.get(i).bewertung) {
                untergrenze = zuegeDieFressen.get(i).bewertung;
            }
            if (obergrenze <= untergrenze) {
                break;
            }
        }
        int besterZug = -100000000;
        for (int i = 0; i < zuegeDieFressen.size(); i++) {
            if (besterZug < zuegeDieFressen.get(i).bewertung) {
                besterZug = zuegeDieFressen.get(i).bewertung;
            }
        }
        if (baseline > besterZug) {
            return baseline;
        }
        return besterZug;


    }

    @Override
    public String name() {
        return "Name: TimeV1; TimePerTurn: " + time + "; Knoten: " + wieVieleHelfer + "; ";
    }
}
