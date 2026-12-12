package tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import records.Student;

public class DecisionTree implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private static final List<String> FEATURES = List.of(
            "studyHours", "extracurricularHours", "sleepHours",
            "socialHours", "physicalActivityHours", "stressLevel");

    private static final String[] BANDS = {"Low", "Medium", "High"};

    private final Node root;

    public DecisionTree(Node root) {
        this.root = root;
    }

    public static DecisionTree train(List<Student> students) {
        return train(students, FEATURES.size(), new Random());
    }

    public static DecisionTree train(
            List<Student> students, int featuresPerSplit, Random random) {
        return train(students, featuresPerSplit, Integer.MAX_VALUE, 2, true, random);
    }

    public static DecisionTree train(List<Student> students, int featuresPerSplit,
            int maxDepth, int minSamplesSplit, boolean includeStress, Random random) {
        return train(students, featuresPerSplit, maxDepth, minSamplesSplit, includeStress,
                new double[]{1, 1, 1}, random);
    }

    public static DecisionTree train(List<Student> students, int featuresPerSplit,
            int maxDepth, int minSamplesSplit, boolean includeStress, double[] classWeights, Random random) {
        return train(students, featuresPerSplit, maxDepth, minSamplesSplit, includeStress, classWeights, 1, random);
    }

    public static DecisionTree train(List<Student> students, int featuresPerSplit,
            int maxDepth, int minSamplesSplit, boolean includeStress, double[] classWeights,
            int minSamplesLeaf, Random random) {
        if (minSamplesLeaf < 1) throw new IllegalArgumentException("Minimum leaf size must be at least 1.");
        if (students.isEmpty()) {
            throw new IllegalArgumentException("Training requires at least one student.");
        }
        List<String> availableFeatures = includeStress ? FEATURES : FEATURES.subList(0, 5);
        if (featuresPerSplit < 1 || featuresPerSplit > availableFeatures.size()) {
            throw new IllegalArgumentException("Invalid number of features per split.");
        }
        if (maxDepth < 0 || minSamplesSplit < 2) {
            throw new IllegalArgumentException("Depth must be nonnegative and minimum split size at least 2.");
        }
        if (classWeights == null || classWeights.length != BANDS.length) {
            throw new IllegalArgumentException("Expected weights for Low, Medium and High.");
        }
        for (double weight : classWeights) {
            if (!Double.isFinite(weight) || weight <= 0) {
                throw new IllegalArgumentException("Class weights must be finite and positive.");
            }
        }

        Node root = buildTree(students, featuresPerSplit, random, availableFeatures,
                0, maxDepth, minSamplesSplit, classWeights.clone(), minSamplesLeaf);
        return new DecisionTree(root);
    }

    public String predict(Student student) {
        Node node = root;

        while (!node.isLeaf()) {
            double value = featureValue(student, node.feature);
            if (value <= node.threshold) {
                node = node.left;
            } else {
                node = node.right;
            }
        }

        return node.band;
    }

    private static Node buildTree(List<Student> students, int featuresPerSplit, Random random,
            List<String> availableFeatures, int depth, int maxDepth, int minSamplesSplit, double[] weights, int minSamplesLeaf) {
        int[] counts = new int[BANDS.length];

        for (Student student : students) {
            counts[bandIndex(student.band)]++;
        }

        int majority = 0;
        for (int i = 1; i < counts.length; i++) {
            if (counts[i] * weights[i] > counts[majority] * weights[majority]) {
                majority = i;
            }
        }

        if (counts[majority] == students.size() || depth >= maxDepth
                || students.size() < minSamplesSplit) {
            return new Node(BANDS[majority]);
        }

        List<String> features = availableFeatures;
        if (featuresPerSplit < availableFeatures.size()) {
            features = new ArrayList<>(availableFeatures);
            Collections.shuffle(features, random);
            features = features.subList(0, featuresPerSplit);
        }

        Split split = findBestSplit(students, features, counts, weights, minSamplesLeaf);
        if (split == null) {
            return new Node(BANDS[majority]);
        }

        List<Student> left = new ArrayList<>();
        List<Student> right = new ArrayList<>();

        for (Student student : students) {
            if (featureValue(student, split.feature) <= split.threshold) {
                left.add(student);
            } else {
                right.add(student);
            }
        }

        Node leftChild = buildTree(left, featuresPerSplit, random, availableFeatures,
                depth + 1, maxDepth, minSamplesSplit, weights, minSamplesLeaf);
        Node rightChild = buildTree(right, featuresPerSplit, random, availableFeatures,
                depth + 1, maxDepth, minSamplesSplit, weights, minSamplesLeaf);

        return new Node(split.feature, split.threshold, leftChild, rightChild);
    }

    private static Split findBestSplit(
            List<Student> students, List<String> features, int[] counts, double[] weights, int minSamplesLeaf) {
        int size = students.size();
        double totalWeight = weightedTotal(counts, weights);
        double bestScore = gini(counts, totalWeight, weights);
        Split bestSplit = null;

        for (String feature : features) {
            List<Student> sorted = new ArrayList<>(students);
            sorted.sort(Comparator.comparingDouble(student -> featureValue(student, feature)));

            int[] leftCounts = new int[BANDS.length];
            int[] rightCounts = counts.clone();

            for (int i = 0; i < size - 1; i++) {
                Student student = sorted.get(i);

                // Move one student from the right group to the left.
                int band = bandIndex(student.band);
                leftCounts[band]++;
                rightCounts[band]--;

                double threshold = featureValue(student, feature);
                double nextValue = featureValue(sorted.get(i + 1), feature);

                // Equal feature values must go to the same branch.
                if (threshold == nextValue || i + 1 < minSamplesLeaf || size - i - 1 < minSamplesLeaf) {
                    continue;
                }

                double leftWeight = weightedTotal(leftCounts, weights);
                double rightWeight = weightedTotal(rightCounts, weights);
                double score = (leftWeight * gini(leftCounts, leftWeight, weights)
                        + rightWeight * gini(rightCounts, rightWeight, weights)) / totalWeight;

                if (score < bestScore) {
                    bestScore = score;
                    bestSplit = new Split(feature, threshold);
                }
            }
        }

        return bestSplit;
    }

    private static double weightedTotal(int[] counts, double[] weights) {
        double total = 0;
        for (int i = 0; i < counts.length; i++) total += counts[i] * weights[i];
        return total;
    }

    private static double gini(int[] counts, double totalWeight, double[] weights) {
        double score = 1.0;

        for (int i = 0; i < counts.length; i++) {
            double fraction = counts[i] * weights[i] / totalWeight;
            score -= fraction * fraction;
        }

        return score;
    }

    private static int bandIndex(String band) {
        switch (band) {
            case "Low":
                return 0;
            case "Medium":
                return 1;
            case "High":
                return 2;
            default:
                throw new IllegalArgumentException("Unknown GPA band: " + band);
        }
    }

    private static double featureValue(Student student, String feature) {
        switch (feature) {
            case "studyHours":
                return student.studyHours;
            case "extracurricularHours":
                return student.extracurricularHours;
            case "sleepHours":
                return student.sleepHours;
            case "socialHours":
                return student.socialHours;
            case "physicalActivityHours":
                return student.physicalActivityHours;
            case "stressLevel":
                return student.stressLevel;
            default:
                throw new IllegalArgumentException("Unknown feature: " + feature);
        }
    }

    private static class Split {
        final String feature;
        final double threshold;

        Split(String feature, double threshold) {
            this.feature = feature;
            this.threshold = threshold;
        }
    }
}
