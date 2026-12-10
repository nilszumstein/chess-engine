package ch.nils.nn;

import ch.nils.players.ExtendAslongTakingV1Player;
import ch.nils.players.NNExtendAslongTakingV1Player;
import ch.nils.players.RandomPlayer;
import ch.nils.tools.Bewertung;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NnTrainer {

    static final private int deepnesDerTestdatenGenerierung = 3;
    static final private int mengeDerTestdaten = 100000;
    static final private File welchesModell = new File("Models/modernModelStandart/[773, 32, 32, 1]");
    static final private int wieVieledurchläufeProGradientDescent = 100;
    static final private float wieGrossEinSchritt = 0.5f; //Grosse Zahl = kleiner schritt
    static final private int schritteWieViele = 1000;
    static final private int wieOftWiederhohlenFürèberprüfung = 100;




    static Random rand = new Random();



    record testBeispiel(String fen, float[] bewertung){}
    static NeuralNetwork.weigthsUndBiases weigthsUndBiases;

    static void main(String[] args) throws IOException {
        NeuralNetwork nn = new NeuralNetwork(welchesModell);



        while(true){
            testBeispiel[] trainingsdatein = trainingsdatenGenerator(deepnesDerTestdatenGenerierung, mengeDerTestdaten, nn).toArray(new testBeispiel[0]);
            boolean wiederhohlen = true;
            int schritt = 0;
            while(schritt < schritteWieViele){

                ArrayList<NeuralNetwork.weigthsUndBiases> alleGradienten = new ArrayList<>();

                for (int i = 0; i < wieVieledurchläufeProGradientDescent; i++) {
                    assert trainingsdatein != null;
                    testBeispiel tb = trainingsdatein[rand.nextInt(trainingsdatein.length)];
                    alleGradienten.add(nn.getGradiant(fenZuZahlen(tb.fen), tb.bewertung));
                }
                for (int i = 0; i < alleGradienten.size(); i++) {
                    for (int j = 0; j < nn.getWeights().size(); j++) {
                        for (int k = 0; k < nn.getWeights().get(j).length; k++) {
                            for (int l = 0; l < nn.getWeights().get(j)[k].length; l++) {
                                nn.getWeights().get(j)[k][l] = nn.getWeights().get(j)[k][l] - alleGradienten.get(i).weigths().get(j)[k][l]  * wieGrossEinSchritt / wieVieledurchläufeProGradientDescent;
                            }
                        }
                    }
                    for (int j = 0; j < nn.getBias().size(); j++) {
                        for (int k = 0; k < nn.getBias().get(j).length; k++) {
                            nn.getBias().get(j)[k] = nn.getBias().get(j)[k] - alleGradienten.get(i).biases().get(j)[k] * wieGrossEinSchritt / wieVieledurchläufeProGradientDescent;
                        }
                    }
                }

                float zwispei = 0f;
                for (int i = 0; i < wieOftWiederhohlenFürèberprüfung; i++) {
                    testBeispiel tb = trainingsdatein[rand.nextInt(trainingsdatein.length)];
                    zwispei = zwispei + nn.costRechner(fenZuZahlen(tb.fen), tb.bewertung);
                }
                zwispei = zwispei / wieOftWiederhohlenFürèberprüfung;
                System.out.println(zwispei);
                schritt++;
            }
            nn.saveNetworkToFile(welchesModell);
        }
    }

    private static ArrayList<testBeispiel> trainingsdatenGenerator(int deepnesDerTestdatenGenerierung, int mengeDerTestdaten, NeuralNetwork nn) {
        ArrayList<testBeispiel> testBeispiele = new ArrayList<>();

        if(nn.getGeneration() == 0){
            while(testBeispiele.size() < mengeDerTestdaten){
                Board board = new Board();
                ExtendAslongTakingV1Player chooser = new ExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung - 1);
                ExtendAslongTakingV1Player testplayer = new ExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung);
                for (int i = 0; i < 8; i++) {
                    board.doMove(new RandomPlayer().chooseMove(board));
                }
                int hz = 0;
                while(!board.isMated() && !board.isDraw() && (hz < 200)){
                    board.doMove(chooser.chooseMove(board));
                    testBeispiele.add(new testBeispiel(board.getFen(), new float[]{testplayer.bewerteStellung(board)}));
                    hz++;
                }
            }
        }else{
            while(testBeispiele.size() < mengeDerTestdaten){
                Board board = new Board();
                NNExtendAslongTakingV1Player chooser = new NNExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung - 1, new NeuralNetwork(new File("Models/modernModelStandart/[773, 32, 32, 1]")));
                NNExtendAslongTakingV1Player testplayer = new NNExtendAslongTakingV1Player(deepnesDerTestdatenGenerierung, new NeuralNetwork(new File("Models/modernModelStandart/[773, 32, 32, 1]")));
                for (int i = 0; i < 8; i++) {
                    board.doMove(new RandomPlayer().chooseMove(board));
                }
                int hz = 0;
                while(!board.isMated() && !board.isDraw() && (hz < 200)){
                    board.doMove(chooser.chooseMove(board));
                    testBeispiele.add(new testBeispiel(board.getFen(), new float[]{testplayer.bewerteStellung(board)}));
                    hz++;
                }
            }
        }


        return testBeispiele;
    }
    static float[] fenZuZahlen(String fen) {
        Board board = new Board();
        board.loadFromFen(fen);
        return BoardAsNumber.boardAsNumber(board);
    }

}
