package ch.nils.nn;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NeuralNetwork {
    private List<float[][]> weights;
    private List<float[]> bias;
    private int[] layers;
    private double score;
    private int generation;
    private String howGeneratet = "ungeändert";
    public record weigthsUndBiases (List<float[][]> weigths, List<float[]> biases) {}


    public NeuralNetwork(File file) {
        loadNetworkFromFile(file);
    }

    public NeuralNetwork(int[] layers) {
        this.layers = layers;
        neuralNetworkInitialParameters();
    }


    void loadNetworkFromFile(File file) {
        try (DataInputStream fileImporter = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            List<float[][]> initalWeights = new ArrayList<>();
            List<float[]> initalBias = new ArrayList<>();
            this.score = fileImporter.readDouble();
            this.generation = fileImporter.readInt();
            int wieVieleSchichtenHatLayers = fileImporter.readInt();
            this.layers = new int[wieVieleSchichtenHatLayers];
            for (int i = 0; i < wieVieleSchichtenHatLayers; i++) {
                this.layers[i] = fileImporter.readInt();
            }
            for (int i = 1; i < layers.length; i++) {
                initalBias.add(new float[layers[i]]);
            }
            for (int i = 0; i < initalBias.size(); i++) {
                for (int j = 0; j < initalBias.get(i).length; j++) {
                    float[] copyOfBiasOne = initalBias.get(i);
                    copyOfBiasOne[j] = fileImporter.readFloat();
                    initalBias.set(i, copyOfBiasOne);
                }
            }

            for (int i = 1; i < layers.length; i++) {
                initalWeights.add(new float[layers[i - 1]][layers[i]]);
            }
            for (int i = 0; i < initalWeights.size(); i++) {
                for (int j = 0; j < initalWeights.get(i).length; j++) {
                    for (int k = 0; k < initalWeights.get(i)[j].length; k++) {
                        float[][] copyOfWeightOne = initalWeights.get(i);
                        copyOfWeightOne[j][k] = fileImporter.readFloat();
                        initalWeights.set(i, copyOfWeightOne);
                    }
                }
            }
            this.weights = initalWeights;
            this.bias = initalBias;
            try {
                this.howGeneratet = String.valueOf(fileImporter.readUTF());
            } catch (EOFException e) {
                this.howGeneratet = "ungeändert";
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    void saveNetworkToFile(File file) throws IOException {
        Files.createDirectories(Path.of(file.getParent()));
        try (DataOutputStream stream = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            stream.writeDouble(score);
            stream.writeInt(generation);
            stream.writeInt(layers.length);
            for (int i = 0; i < layers.length; i++) {
                stream.writeInt(layers[i]);
            }
            for (int i = 0; i < bias.size(); i++) {
                for (int j = 0; j < bias.get(i).length; j++) {
                    stream.writeFloat(bias.get(i)[j]);
                }
            }
            for (int i = 0; i < weights.size(); i++) {
                for (int j = 0; j < weights.get(i).length; j++) {
                    for (int k = 0; k < weights.get(i)[j].length; k++) {
                        stream.writeFloat(weights.get(i)[j][k]);
                    }
                }
            }
            stream.writeUTF(howGeneratet);
        }
    }

    public void generationErhöhen() {
        this.generation++;
    }

    public float[] vorwertsRechnen(float[] inputFloats) {
        float[] zwispeiLayer1 = inputFloats;
        float[] zwispeiLayer2;
        for (int i = 0; i < weights.size(); i++) {
            zwispeiLayer2 = new float[layers[i + 1]];
            for (int j = 0; j < layers[i]; j++) {
                if (zwispeiLayer1[j] == 0) {
                } else {
                    for (int k = 0; k < layers[i + 1]; k++) {
                        zwispeiLayer2[k] = zwispeiLayer2[k] + weights.get(i)[j][k] * zwispeiLayer1[j];
                    }
                }
            }
            for (int j = 0; j < layers[i + 1]; j++) {
                zwispeiLayer2[j] = (float) (1 / (1 + Math.exp(-(zwispeiLayer2[j] + bias.get(i)[j]))));
            }
            zwispeiLayer1 = zwispeiLayer2;
        }
        return zwispeiLayer1;
    }

    public void gewichteBiaseLeichtVerändern(double warscheinlichkeitZuMutieren) {
        Random random = new Random();
        List<float[][]> initalWeights = this.weights;
        List<float[]> initalBias = this.bias;

        for (int i = 0; i < initalBias.size(); i++) {
            for (int j = 0; j < initalBias.get(i).length; j++) {
                if (random.nextFloat(0, 1) < warscheinlichkeitZuMutieren) {
                    float[] copyOfBiasOne = initalBias.get(i);
                    copyOfBiasOne[j] = copyOfBiasOne[j] + (float) (random.nextGaussian() / (100 * Math.sqrt(warscheinlichkeitZuMutieren)));
                    initalBias.set(i, copyOfBiasOne);
                }
            }
        }
        for (int i = 0; i < initalWeights.size(); i++) {
            for (int j = 0; j < initalWeights.get(i).length; j++) {
                for (int k = 0; k < initalWeights.get(i)[j].length; k++) {
                    if (random.nextFloat(0, 1) < warscheinlichkeitZuMutieren) {
                        float[][] copyOfWeightOne = initalWeights.get(i);
                        copyOfWeightOne[j][k] = copyOfWeightOne[j][k] + (float) (random.nextGaussian() / (100 * Math.sqrt(warscheinlichkeitZuMutieren)));
                        initalWeights.set(i, copyOfWeightOne);
                    }
                }
            }
        }
        this.weights = initalWeights;
        this.bias = initalBias;
    }

    private void neuralNetworkInitialParameters() {
        Random random = new Random();
        List<float[][]> initalWeights = new ArrayList<>();
        List<float[]> initalBias = new ArrayList<>();

        for (int i = 1; i < layers.length; i++) {
            initalBias.add(new float[layers[i]]);
        }
        for (int i = 0; i < initalBias.size(); i++) {
            for (int j = 0; j < initalBias.get(i).length; j++) {
                float[] copyOfBiasOne = initalBias.get(i);
                copyOfBiasOne[j] = (float) (random.nextGaussian() / 10);
                initalBias.set(i, copyOfBiasOne);
            }
        }

        for (int i = 1; i < layers.length; i++) {
            initalWeights.add(new float[layers[i - 1]][layers[i]]);
        }
        for (int i = 0; i < initalWeights.size(); i++) {
            for (int j = 0; j < initalWeights.get(i).length; j++) {
                for (int k = 0; k < initalWeights.get(i)[j].length; k++) {
                    float[][] copyOfWeightOne = initalWeights.get(i);
                    copyOfWeightOne[j][k] = (float) (random.nextGaussian() / 10);
                    initalWeights.set(i, copyOfWeightOne);
                }
            }
        }
        this.weights = initalWeights;
        this.bias = initalBias;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getGeneration() {
        return generation;
    }

    public void setGeneration(int generation) {
        this.generation = generation;
    }

    public int[] getLayers() {
        return layers;
    }

    public void setLayers(int[] layers) {
        this.layers = layers;
    }

    public List<float[][]> getWeights() {
        return weights;
    }

    public void setWeights(List<float[][]> weights) {
        this.weights = weights;
    }

    public List<float[]> getBias() {
        return bias;
    }

    public void setBias(List<float[]> bias) {
        this.bias = bias;
    }

    public String getHowGenerated() {
        return howGeneratet;
    }

    public void setHowGeneratet(String howGeneratet) {
        this.howGeneratet = howGeneratet;
    }

    public float costRechner(float[] eingabe, float[] ziel){
        float[] erhaltenesErgebnis = this.vorwertsRechnen(eingabe);
        float ergebniss = 0;
        for (int i = 0; i < ziel.length; i++) {
            ergebniss = ergebniss + (erhaltenesErgebnis[i] - ziel[i]) * (erhaltenesErgebnis[i] - ziel[i]);
        }
        return ergebniss;
    }

    public weigthsUndBiases getGradiant(float[] eingabe, float[] ziel){
        ArrayList<float[]> neuronsActualValue = new ArrayList<>();
        ArrayList<float[]> neuronsRelativeStrength = new ArrayList<>();


        List<float[][]> gradiantsOfWeigths = new ArrayList<>();
        for (int i = 0; i < weights.size(); i++) {
            gradiantsOfWeigths.add(new float[layers[i]][layers[i + 1]]);
        }
        List<float[]> gradiantsOfBiases = new ArrayList<>();
        for (int i = 0; i < bias.size(); i++) {
            gradiantsOfBiases.add(new float[layers[i + 1]]);
        }


        float derivative = 0.001F;
        final float originalCost = costRechner(eingabe, ziel);
        float zwispeicost;
        float cost = 0f;
        for (int i = 0; i < layers.length; i++) {
            neuronsRelativeStrength.add(new float[layers[i]]);
        }
        float[] zwispeiLayer1 = eingabe;
        float[] zwispeiLayer2;
        neuronsActualValue.add(zwispeiLayer1);
        for (int i = 0; i < weights.size(); i++) {
            zwispeiLayer2 = new float[layers[i + 1]];
            for (int j = 0; j < layers[i]; j++) {
                if (zwispeiLayer1[j] == 0) {
                } else {
                    for (int k = 0; k < layers[i + 1]; k++) {
                        zwispeiLayer2[k] = zwispeiLayer2[k] + weights.get(i)[j][k] * zwispeiLayer1[j];
                    }
                }
            }
            for (int j = 0; j < layers[i + 1]; j++) {
                zwispeiLayer2[j] = (float) (1 / (1 + Math.exp(-(zwispeiLayer2[j] + bias.get(i)[j]))));
            }
            neuronsActualValue.add(zwispeiLayer2);
            zwispeiLayer1 = zwispeiLayer2;
        }


        for (int i = 0; i < layers[layers.length - 1]; i++) {
            neuronsActualValue.get(layers.length - 1)[i] = neuronsActualValue.get(layers.length - 1)[i] + derivative;
            cost = 0f;
            for (int j = 0; j < neuronsActualValue.get(layers.length - 1).length; j++) {
                cost = cost + ((ziel[j] - neuronsActualValue.getLast()[j]) * (ziel[j] - neuronsActualValue.getLast()[j]));
            }
            neuronsActualValue.get(layers.length - 1)[i] = neuronsActualValue.get(layers.length - 1)[i] - derivative;
            neuronsRelativeStrength.getLast()[i] = (cost - originalCost) / derivative;
        }


        for (int i = layers.length - 1; i > 0; i--) {
            for (int j = 0; j < layers[i]; j++) {
                gradiantsOfBiases.get(i - 1)[j] = (float) (((1 / (1 + Math.exp(-(Math.log(neuronsActualValue.get(i)[j] / (1 - neuronsActualValue.get(i)[j])) + derivative)))) - neuronsActualValue.get(i)[j]) / derivative) * neuronsRelativeStrength.get(i)[j];
            }
            //./////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            float [] layerdiegeradeangeschautwird = new float[layers[i - 1]];
            float[] original = neuronsActualValue.get(i);
            for (int j = 0; j < layers[i - 1]; j++) {
                for (int k = 0; k < layers[i]; k++) {
                    weights.get(i - 1)[j][k] = weights.get(i - 1)[j][k] + derivative;
                }

                zwispeiLayer1 = neuronsActualValue.get(i - 1);
                zwispeiLayer2 = new float[layers[i]];


                for (int k = 0; k < zwispeiLayer2.length; k++) {
                    float zwispei = 0;
                    for (int l = 0; l < zwispeiLayer1.length; l++) {
                        zwispei = zwispei + zwispeiLayer1[l] * weights.get(i - 1)[l][k];
                    }
                    zwispeiLayer2[k] = (float) (1 / ( 1 + Math.exp(-(zwispei + bias.get(i - 1)[k]))));
                }


                for (int k = 0; k < zwispeiLayer2.length; k++) {
                    gradiantsOfWeigths.get(i - 1)[j][k] = (zwispeiLayer2[k] - original[k]) / derivative * neuronsRelativeStrength.get(i)[k];
                }
                //Hier muss der Code hin, um mit dem neuen wheigths die neuronen der schicht i nochmal zu berechnen, die neuen neuronen mit den alten (original ) zu vergleichen, und daraus die wichtikeit der einzelnen wheigts zu berechnen ###Wichtig biase und sigmoid nicht vergessen####
                //ich muss für jedes einzelne wheigth hat jetzt eine gewichtigung im vergleich zu dem nächsten neuron. das muss ih cjetzt noch multiplizieren, um die gewichtigung im vergelcih zu cost zu berechnen. das trage ich dann ein gradiantOfBiases ein.


                for (int k = 0; k < layers[i]; k++) {
                    weights.get(i - 1)[j][k] = weights.get(i - 1)[j][k] - derivative;
                }
            }
            //.///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////



            if(i != 1) {
                for (int j = 0; j < layers[i - 1]; j++) {
                    float zusammen = 0;
                    for (int k = 0; k < layers[i]; k++) {
                        zusammen = zusammen + gradiantsOfWeigths.get(i - 1)[j][k] * gradiantsOfBiases.get(i - 1)[k];
                    }
                    neuronsRelativeStrength.get(i - 1)[j] = zusammen;
                }
            }
        }







        return new weigthsUndBiases(gradiantsOfWeigths, gradiantsOfBiases);


    }
}
