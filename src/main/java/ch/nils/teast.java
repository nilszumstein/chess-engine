package ch.nils;

import ch.nils.nn.NeuralNetwork;

import java.io.File;
import java.io.IOException;

public class teast {
    static void main(String[] args) {
        NeuralNetwork nnnnn = new NeuralNetwork(new File("Models/modernModelStandart/[773, 32, 32, 1]"));
        nnnnn.setGeneration(0);
        try {
            nnnnn.saveNetworkToFile(new File("Models/modernModelStandart/[773, 32, 32, 1]"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
