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
        if (students.isEmpty()) {
            throw new IllegalArgumentException("Training requires at least one student.");
        }

        if (numberOfTrees < 1) {
            throw new IllegalArgumentException("The forest needs at least one tree.");
        }

        List<DecisionTree> trees = new ArrayList<>();

        for (int i = 0; i < numberOfTrees; i++) {
            List<Student> sample = new ArrayList<>();

            for (int j = 0; j < students.size(); j++) {
                int randomIndex = random.nextInt(students.size());
                sample.add(students.get(randomIndex));
            }

            DecisionTree tree = DecisionTree.train(sample, featuresPerSplit, random);
            trees.add(tree);
        }

        return new RandomForest(trees);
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