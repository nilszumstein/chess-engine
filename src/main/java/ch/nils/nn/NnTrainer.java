package ch.nils.nn;

import com.github.bhlangonijr.chesslib.Board;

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
    static final private int wieGrossEinSchritt = 100; //Grosse Zahl = kleiner schritt
    static final private float wannFortfahren = 0.005f; //Grosse Zahl = kleiner schritt
    static Random rand = new Random();



    record testBeispiel(Board board, float[] bewertung){}
    static NeuralNetwork.weigthsUndBiases weigthsUndBiases;

    static void main(String[] args) throws IOException {
        NeuralNetwork nn = new NeuralNetwork(welchesModell);



        while(true){
            testBeispiel[] trainingsdatein = trainingsdatenGenerator(deepnesDerTestdatenGenerierung, mengeDerTestdaten, nn);
            boolean wiederhohlen = true;
            while(wiederhohlen){

                ArrayList<NeuralNetwork.weigthsUndBiases> alleGradienten = new ArrayList<>();

                for (int i = 0; i < wieVieledurchläufeProGradientDescent; i++) {
                    testBeispiel tb = trainingsdatein[rand.nextInt(trainingsdatein.length)];
                    alleGradienten.add(nn.getGradiant(BoardAsNumber.boardAsNumber(tb.board), tb.bewertung));
                }
                for (int i = 0; i < alleGradienten.size(); i++) {
                    for (int j = 0; j < nn.getWeights().size(); j++) {
                        for (int k = 0; k < nn.getWeights().get(j).length; k++) {
                            for (int l = 0; l < nn.getWeights().get(j)[k].length; l++) {
                                nn.getWeights().get(j)[k][l] = nn.getWeights().get(j)[k][l] - alleGradienten.get(i).weigths().get(j)[k][l]  / wieGrossEinSchritt;
                            }
                        }
                    }
                    for (int j = 0; j < nn.getBias().size(); j++) {
                        for (int k = 0; k < nn.getBias().get(j).length; k++) {
                            nn.getBias().get(j)[k] = nn.getBias().get(j)[k] - alleGradienten.get(i).biases().get(j)[k];
                        }
                    }
                }
                nn.saveNetworkToFile(welchesModell);
                testBeispiel tb = trainingsdatein[rand.nextInt(trainingsdatein.length)];

                if(nn.costRechner(BoardAsNumber.boardAsNumber(tb.board), tb.bewertung) < wannFortfahren){
                    wiederhohlen = false;
                }

            }
        }
    }

    private static testBeispiel[] trainingsdatenGenerator(int deepnesDerTestdatenGenerierung, int mengeDerTestdaten, NeuralNetwork nn) {
        //hier muss ih den code für die Trainingsbeispielee schreiben
    }


}
