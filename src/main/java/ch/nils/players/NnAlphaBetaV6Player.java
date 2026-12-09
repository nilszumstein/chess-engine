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

public class NnAlphaBetaV6Player extends Player {
    private final int deepness;
    private Random random;
    NeuralNetwork nn;

    public NnAlphaBetaV6Player(int deepnes, File welchesNN) {
        this.deepness = deepnes;
        Random randTemp = new Random();
        this.seedForRandom = randTemp.nextLong();
        this.random = new Random(seedForRandom);
        this.nn = new NeuralNetwork(welchesNN);
    }

    private long wieVieleHelfer = 0;
    private long seedForRandom;

    public NnAlphaBetaV6Player(long seedForRandom, int deepness) {
        this.seedForRandom = seedForRandom;
        this.deepness = deepness;
        this.random = new Random(seedForRandom);
    }

    record zugMitWertung(Move zug, int bewertung) {
    }


    @Override
    public Move chooseMove(Board board) {
        List<zugMitWertung> zuege = new ArrayList<zugMitWertung>();
        Move[] tempMoves = board.legalMoves().toArray(new Move[0]);
        for (int i = 0; i < tempMoves.length; i++) {
            zuege.add(new zugMitWertung(tempMoves[i], 0));
        }
        for (int i = 0; i < zuege.size(); i++) {
            board.doMove(zuege.get(i).zug);
            zuege.set(i, new zugMitWertung(zuege.get(i).zug, -meinehelfer(board, 2 - 1, -1000000, 1000000)));
            board.undoMove();
        }
        zuege.sort(Comparator.comparingInt(zugMitWertung::bewertung).reversed());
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
        wieVieleHelfer++;
        if (board.isMated()) {
            return -100000;
        }
        if (board.isDraw()) {
            return 0;
        }
        if (deepness == 0) {
            if(board.getSideToMove() == Side.WHITE){
                return (int) ((nn.vorwertsRechnen(BoardAsNumber.boardAsNumber(board))[0]  - 0.5) * 2000);
            }else{
                return (int) -((nn.vorwertsRechnen(BoardAsNumber.boardAsNumber(board))[0]  - 0.5) * 2000);
            }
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

    @Override
    public String name() {
        return "Name: AlphaBetaV6; Depth: " + deepness + "; Knoten: " + wieVieleHelfer + "; ";
    }
}
