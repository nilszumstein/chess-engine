package ch.nils.nn;

import ch.nils.players.ExtendAslongTakingV1Player;
import ch.nils.players.NNExtendAslongTakingV1Player;
import ch.nils.players.RandomPlayer;
import ch.nils.tools.Bewertung;
import ch.nils.tools.Partie;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class NnTrainer {

    static final private int deepnesDerTestdatenGenerierung = 3;
    static final private int wieVieleSpieleFürTrainingsdaten = 1000;
    static final private File welchesModell = new File("Models/modernModelStandart/[773, 32, 32, 1]");
    static final private File laufendeKopie = new File("Models/modernModelStandart/copy/[773, 32, 32, 1]");
    static final private int wieVieledurchläufeProGradientDescent = 100;
    static final private float wieGrossEinSchritt = 0.5f; //Grosse Zahl = kleiner schritt
    static final private int schritteWieViele = 30000;
    static final private int wieVieleDatenFürCostTesten = 1000;
    static final private int wieVieleSpieleBeimüberprüfenObBereitFürNextLevel = 100;
    static final private float benötigteWinpercenticeUmWeiterZuKommen = 0.65f;


    static Random rand = new Random();


    record testBeispiel(String fen, float[] bewertung) {
    }

    static NeuralNetwork.weigthsUndBiases weigthsUndBiases;

    static void main(String[] args) throws IOException {
        NeuralNetwork nn = new NeuralNetwork(welchesModell);


        while (true) {
            testBeispiel[] trainingsdatein = trainingsdatenGenerator(deepnesDerTestdatenGenerierung, wieVieleSpieleFürTrainingsdaten, nn).toArray(new testBeispiel[0]);
            boolean wiederhohlen = true;

            while (wiederhohlen) {
                int schritt = 0;
                while (schritt < schritteWieViele) {

                    ArrayList<NeuralNetwork.weigthsUndBiases> alleGradienten = new ArrayList<>();

                    for (int i = 0; i < wieVieledurchläufeProGradientDescent; i++) {
                        testBeispiel tb = trainingsdatein[rand.nextInt(trainingsdatein.length)];
                        alleGradienten.add(nn.getGradiant(fenZuZahlen(tb.fen), tb.bewertung));
                    }
                    for (int i = 0; i < alleGradienten.size(); i++) {
                        for (int j = 0; j < nn.getWeights().size(); j++) {
                            for (int k = 0; k < nn.getWeights().get(j).length; k++) {
                                for (int l = 0; l < nn.getWeights().get(j)[k].length; l++) {
                                    nn.getWeights().get(j)[k][l] = nn.getWeights().get(j)[k][l] - alleGradienten.get(i).weigths().get(j)[k][l] * wieGrossEinSchritt / wieVieledurchläufeProGradientDescent;
                                }
                            }
                        }
                        for (int j = 0; j < nn.getBias().size(); j++) {
                            for (int k = 0; k < nn.getBias().get(j).length; k++) {
                                nn.getBias().get(j)[k] = nn.getBias().get(j)[k] - alleGradienten.get(i).biases().get(j)[k] * wieGrossEinSchritt / wieVieledurchläufeProGradientDescent;
                            }
                        }
                    }


                    if (schritt % 1000 == 0) {
                        float zwispei = 0f;
                        for (int i = 0; i < wieVieleDatenFürCostTesten; i++) {
                            testBeispiel tb = trainingsdatein[rand.nextInt(trainingsdatein.length)];
                            zwispei = zwispei + nn.costRechner(fenZuZahlen(tb.fen), tb.bewertung);
                        }
                        zwispei = zwispei / wieVieleDatenFürCostTesten;
                        System.out.println(zwispei);
                    }
                    schritt++;
                }
                Partie partie = new Partie();
                ArrayList<Integer> zwispei;
                if (!(nn.getGeneration() == 0)) {
                    NNExtendAslongTakingV1Player p1 = new NNExtendAslongTakingV1Player(2, nn);
                    NNExtendAslongTakingV1Player p2 = new NNExtendAslongTakingV1Player(2, new NeuralNetwork(new File("Models/modernModelStandart/[773, 32, 32, 1]")));
                    zwispei = partie.partieSpielenLassen(p1, p2, wieVieleSpieleBeimüberprüfenObBereitFürNextLevel);
                } else {
                    NNExtendAslongTakingV1Player p1 = new NNExtendAslongTakingV1Player(2, nn);
                    ExtendAslongTakingV1Player p2 = new ExtendAslongTakingV1Player(2);
                    zwispei = partie.partieSpielenLassen(p1, p2, wieVieleSpieleBeimüberprüfenObBereitFürNextLevel);
                }
                int zwispeiInt = 0;
                int goal = (int) (wieVieleSpieleBeimüberprüfenObBereitFürNextLevel * benötigteWinpercenticeUmWeiterZuKommen - wieVieleSpieleBeimüberprüfenObBereitFürNextLevel / 2);
                for (int i = 0; i < zwispei.size(); i++) {
                    zwispeiInt = zwispeiInt + zwispei.get(i);
                }
                if (zwispeiInt > goal) {
                    if (nn.getGeneration() == 0) {
                        nn.generationErhöhen();
                    }
                    //wiederhohlen = false;
                    nn.saveNetworkToFile(laufendeKopie);
                }
                nn.saveNetworkToFile(laufendeKopie);
            }
            nn.saveNetworkToFile(welchesModell);
        }
    }

    private static ArrayList<testBeispiel> trainingsdatenGenerator(int deepnesDerTestdatenGenerierung, int wieVieleSpieleFürTrainingsdaten, NeuralNetwork nn) {

        List<testBeispiel> testBeispiele = Collections.synchronizedList(new ArrayList<>());
        if (nn.getGeneration() == 0) {
            ArrayList<Board> alleSpiele = new ArrayList<Board>();
            for (int i = 0; i < wieVieleSpieleFürTrainingsdaten; i++) {
                alleSpiele.add(new Board());
            }
            alleSpiele.parallelStream().forEach(board -> {
                ExtendAslongTakingV1Player chooser = new ExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung - 1);
                ExtendAslongTakingV1Player testplayer = new ExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung);
                ArrayList<testBeispiel> kleinTest = new ArrayList<>();
                for (int i = 0; i < 8; i++) {
                    if ((board.isMated() || board.isDraw())) {
                        break;
                    }
                    board.doMove(new RandomPlayer().chooseMove(board));
                }
                int hz = 0;
                while (!board.isMated() && !board.isDraw() && (hz < 200)) {
                    board.doMove(chooser.chooseMove(board));
                    kleinTest.add(new testBeispiel(board.getFen(), new float[]{testplayer.bewerteStellung(board)}));
                    hz++;
                }
                if (board.isMated() && board.getSideToMove() == Side.WHITE) {
                    for (int i = 0; i < kleinTest.size(); i++) {
                        kleinTest.get(i).bewertung[0] = (float) (kleinTest.get(i).bewertung[0] * 0.7);
                    }
                } else if (board.isMated() && board.getSideToMove() == Side.BLACK) {
                    for (int i = 0; i < kleinTest.size(); i++) {
                        kleinTest.get(i).bewertung[0] = (float) (kleinTest.get(i).bewertung[0] * 0.7 + 0.3);
                    }
                } else {
                    for (int i = 0; i < kleinTest.size(); i++) {
                        kleinTest.get(i).bewertung[0] = (float) (kleinTest.get(i).bewertung[0] * 0.7 + 0.15);
                    }
                }
                testBeispiele.addAll(kleinTest);
            });


        } else {
            ArrayList<Board> alleSpiele = new ArrayList<Board>();
            for (int i = 0; i < wieVieleSpieleFürTrainingsdaten; i++) {
                alleSpiele.add(new Board());
            }
            alleSpiele.parallelStream().forEach(board -> {
                NNExtendAslongTakingV1Player chooser = new NNExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung - 1, new NeuralNetwork(new File("Models/modernModelStandart/[773, 32, 32, 1]")));
                NNExtendAslongTakingV1Player testplayer = new NNExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung, new NeuralNetwork(new File("Models/modernModelStandart/[773, 32, 32, 1]")));
                ArrayList<testBeispiel> kleinTest = new ArrayList<>();
                for (int i = 0; i < 8; i++) {
                    if (!(board.isMated() || board.isDraw())) {
                        board.doMove(new RandomPlayer().chooseMove(board));
                    }
                }
                int hz = 0;
                while (!board.isMated() && !board.isDraw() && (hz < 200)) {
                    board.doMove(chooser.chooseMove(board));
                    kleinTest.add(new testBeispiel(board.getFen(), new float[]{testplayer.bewerteStellung(board)}));
                    hz++;
                }
                if (board.isMated() && board.getSideToMove() == Side.WHITE) {
                    for (int i = 0; i < kleinTest.size(); i++) {
                        kleinTest.get(i).bewertung[0] = (float) (kleinTest.get(i).bewertung[0] * 0.7);
                    }
                } else if (board.isMated() && board.getSideToMove() == Side.BLACK) {
                    for (int i = 0; i < kleinTest.size(); i++) {
                        kleinTest.get(i).bewertung[0] = (float) (kleinTest.get(i).bewertung[0] * 0.7 + 0.3);
                    }
                } else {
                    for (int i = 0; i < kleinTest.size(); i++) {
                        kleinTest.get(i).bewertung[0] = (float) (kleinTest.get(i).bewertung[0] * 0.7 + 0.15);
                    }
                }
                testBeispiele.addAll(kleinTest);
            });
        }

        return new ArrayList<>(testBeispiele);
    }

    static float[] fenZuZahlen(String fen) {
        Board board = new Board();
        board.loadFromFen(fen);
        return BoardAsNumber.boardAsNumber(board);
    }

}
