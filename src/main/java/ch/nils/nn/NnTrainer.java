package ch.nils.nn;

import com.github.bhlangonijr.chesslib.Board;

import java.util.ArrayList;
import java.util.List;

public class NnTrainer {
    record testBeispiel(Board board, float bewertung){}
    public record weigthsUndBiases (List<float[][]> weigths, List<float[]> biases) {}
    static void main(String[] args) {

        while(true){
            testBeispiel[] trainingsdatein = trainingsdatenGenerator(2, 1000000);
            boolean wiederhohlen = true;
            while(wiederhohlen){

                ArrayList<weigthsUndBiases> alleGradienten = new ArrayList<>();

                for (int i = 0; i < 100; i++) {

                }








            }





        }

    }

    private static testBeispiel[] trainingsdatenGenerator(int deepnes, int wieViele) {

    }




}
