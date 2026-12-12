package tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import records.Student;

public class RandomForest implements java.io.Serializable {

    private static final long serialVersionUID = 1L;
    
    private final List<DecisionTree> trees;

    private RandomForest(List<DecisionTree> trees) {
        this.trees = trees;
    }

    public static RandomForest train(
            List<Student> students, int numberOfTrees, int featuresPerSplit) {
        return train(students, numberOfTrees, featuresPerSplit, new Random());
    }

    public static RandomForest train(
            List<Student> students, int numberOfTrees, int featuresPerSplit, Random random) {
        return train(students, numberOfTrees, featuresPerSplit, Integer.MAX_VALUE, 2, true, random);
    }

    public static RandomForest train(List<Student> students, int numberOfTrees,
            int featuresPerSplit, int maxDepth, int minSamplesSplit, boolean includeStress, Random random) {
        return train(students, numberOfTrees, featuresPerSplit, maxDepth, minSamplesSplit,
                includeStress, 0.0, random);
    }

    public static RandomForest train(List<Student> students, int numberOfTrees,
            int featuresPerSplit, int maxDepth, int minSamplesSplit, boolean includeStress,
            double classWeightStrength, Random random) {
        return train(students, numberOfTrees, featuresPerSplit, maxDepth, minSamplesSplit,
                includeStress, classWeightStrength, 1, random);
    }

    public static RandomForest train(List<Student> students, int numberOfTrees,
            int featuresPerSplit, int maxDepth, int minSamplesSplit, boolean includeStress,
            double classWeightStrength, int minSamplesLeaf, Random random) {
        if (students.isEmpty()) {
            throw new IllegalArgumentException("Training requires at least one student.");
        }

        if (numberOfTrees < 1) {
            throw new IllegalArgumentException("The forest needs at least one tree.");
        }

        // Use only this call's training rows, never its validation or test rows.
        double[] classWeights = calculateClassWeights(students, classWeightStrength);
        List<DecisionTree> trees = new ArrayList<>();

        for (int i = 0; i < numberOfTrees; i++) {
            List<Student> sample = new ArrayList<>();

            for (int j = 0; j < students.size(); j++) {
                int randomIndex = random.nextInt(students.size());
                sample.add(students.get(randomIndex));
            }

            DecisionTree tree = DecisionTree.train(sample, featuresPerSplit,
                    maxDepth, minSamplesSplit, includeStress, classWeights, minSamplesLeaf, random);
            trees.add(tree);
        }

        return new RandomForest(trees);
    }

    static double[] calculateClassWeights(List<Student> students, double strength) {
        if (students.isEmpty() || !Double.isFinite(strength) || strength < 0 || strength > 1) {
            throw new IllegalArgumentException("Weight strength must be between 0 and 1; training data is required.");
        }
        int[] counts = new int[3];
        for (Student s : students) {
            int band = switch (s.band) {
                case "Low" -> 0;
                case "Medium" -> 1;
                case "High" -> 2;
                default -> throw new IllegalArgumentException("Unknown band: " + s.band);
            };
            counts[band]++;
        }
        double[] weights = new double[3];
        for (int i = 0; i < weights.length; i++) {
            // 0 = equal weights, 1 = inverse-frequency weights; intermediate values are gentler.
            weights[i] = counts[i] == 0 ? 1.0 : Math.pow(students.size() / (3.0 * counts[i]), strength);
        }
        return weights;
    }

    public String predict(Student student) {
        int lowVotes = 0;
        int mediumVotes = 0;
        int highVotes = 0;

        for (DecisionTree tree : trees) {
            String band = tree.predict(student);

            switch (band) {
                case "Low":
                    lowVotes++;
                    break;
                case "Medium":
                    mediumVotes++;
                    break;
                case "High":
                    highVotes++;
                    break;
                default:
                    throw new IllegalStateException("Unknown predicted band: " + band);
            }
        }

        if (lowVotes >= mediumVotes && lowVotes >= highVotes) {
            return "Low";
        }

        if (mediumVotes >= highVotes) {
            return "Medium";
        }

        return "High";
    }
}
