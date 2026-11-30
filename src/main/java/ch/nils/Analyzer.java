package ch.nils;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Analyzer {
    static void main(String[] args) {
        int[] layers = {773, 32, 32, 1};
        File[] ordners = new File("Models/allDiffrentLayers/" + Arrays.toString(layers) + "/").listFiles(File::isDirectory);
        List<NeuralNetwork> alleNeuralesNetworkes = new ArrayList<NeuralNetwork>();
        for (int i = 1; i < ordners.length; i++) {
            File[] fileses = new File("Models/allDiffrentLayers/" + Arrays.toString(layers) + "/" + i + "/").listFiles();
            for (int j = 0; j < fileses.length; j++) {
                alleNeuralesNetworkes.add(new NeuralNetwork(new File("Models/allDiffrentLayers/" + Arrays.toString(layers) + "/" + i + "/" + j)));
            }
        }
        String ergenbinss = "";
        ergenbinss = "Score;Layers;Generation;HowGenerated;\n";
        for (int i = 0; i < alleNeuralesNetworkes.size(); i++) {
            ergenbinss = ergenbinss + alleNeuralesNetworkes.get(i).getScore();
            ergenbinss = ergenbinss + ";";
            ergenbinss = ergenbinss + alleNeuralesNetworkes.get(i).getLayers();
            ergenbinss = ergenbinss + ";";
            ergenbinss = ergenbinss + alleNeuralesNetworkes.get(i).getGeneration();
            ergenbinss = ergenbinss + ";";
            ergenbinss = ergenbinss + alleNeuralesNetworkes.get(i).getHowGeneratet();
            ergenbinss = ergenbinss + ";";
            ergenbinss = ergenbinss + alleNeuralesNetworkes.get(i);
            ergenbinss = ergenbinss + ";";
            ergenbinss = ergenbinss + "\n";
        }
        try {
            FileWriter myWriter = new FileWriter("Analysen/" + String.valueOf(System.currentTimeMillis()) +".csv");
        }catch (Exception e){
        }
    }
}
