package ch.nils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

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
        for (int i = 0; i < ordners.length; i++) {
            File[] fileses = new File("Models/allDiffrentLayers/" + Arrays.toString(layers) + "/" + i + "/").listFiles(File::isDirectory);
            for (int j = 0; j < fileses.length; j++) {
                alleNeuralesNetworkes.add(new NeuralNetwork(new File("Models/allDiffrentLayers/" + Arrays.toString(layers) + "/" + i + "/" + j)));
            }
        }
        Gson gsonBuilder = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter("Analysen/" + String.valueOf(System.currentTimeMillis()) + ".json")) {
            gsonBuilder.toJson(alleNeuralesNetworkes, writer);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
