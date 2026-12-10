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
        if (students.isEmpty()) {
            throw new IllegalArgumentException("Training requires at least one student.");
        }
        if (featuresPerSplit < 1 || featuresPerSplit > FEATURES.size()) {
            throw new IllegalArgumentException("Choose between 1 and 6 features per split.");
        }

        Node root = buildTree(students, featuresPerSplit, random);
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

    private static Node buildTree(List<Student> students, int featuresPerSplit, Random random) {
        int[] counts = new int[BANDS.length];

        for (Student student : students) {
            counts[bandIndex(student.band)]++;
        }

        int majority = 0;
        for (int i = 1; i < counts.length; i++) {
            if (counts[i] > counts[majority]) {
                majority = i;
            }
        }

        if (counts[majority] == students.size()) {
            return new Node(BANDS[majority]);
        }

        List<String> features = FEATURES;
        if (featuresPerSplit < FEATURES.size()) {
            features = new ArrayList<>(FEATURES);
            Collections.shuffle(features, random);
            features = features.subList(0, featuresPerSplit);
        }

        Split split = findBestSplit(students, features, counts);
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

        Node leftChild = buildTree(left, featuresPerSplit, random);
        Node rightChild = buildTree(right, featuresPerSplit, random);

        return new Node(split.feature, split.threshold, leftChild, rightChild);
    }

    private static Split findBestSplit(
            List<Student> students, List<String> features, int[] counts) {
        int size = students.size();
        double bestScore = gini(counts, size);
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
                if (threshold == nextValue) {
                    continue;
                }

                int leftSize = i + 1;
                int rightSize = size - leftSize;
                double score = (leftSize * gini(leftCounts, leftSize)
                        + rightSize * gini(rightCounts, rightSize)) / size;

                if (score < bestScore) {
                    bestScore = score;
                    bestSplit = new Split(feature, threshold);
                }
            }
        }

        return bestSplit;
    }

    private static double gini(int[] counts, int size) {
        double score = 1.0;

        for (int count : counts) {
            double fraction = (double) count / size;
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