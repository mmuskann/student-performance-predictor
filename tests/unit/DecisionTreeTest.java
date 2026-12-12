package unit;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import records.Student;
import tree.DecisionTree;
import tree.Node;

import static org.junit.jupiter.api.Assertions.*;

class DecisionTreeTest {
    @Test
    @DisplayName("One band in training produces one answer")
    void pureLeaf() {
        var tree = DecisionTree.train(List.of(student(2, "Low"), student(5, "Low")));
        assertEquals("Low", tree.predict(student(6, null)));
    }

    @Test
    @DisplayName("Choose the split that produces pure Low and High groups")
    void bestSplit() {
        var rows = List.of(student(2, "Low"), student(4, "Low"), student(5, "Low"),
                student(6, "High"), student(8, "High"));
        var tree = DecisionTree.train(rows, 6, 1, 2, true, new Random(42));
        assertEquals("Low", tree.predict(student(4, null)));
        assertEquals("Low", tree.predict(student(5, null)));
        assertEquals("High", tree.predict(student(5.5, null)));
        assertEquals("High", tree.predict(student(8, null)));
    }

    @Test
    @DisplayName("An input equal to a split threshold goes left")
    void thresholdGoesLeft() {
        var tree = new DecisionTree(new Node("studyHours", 5, new Node("Low"), new Node("High")));
        assertEquals("Low", tree.predict(student(5, null)));
        assertEquals("High", tree.predict(student(5.01, null)));
    }

    @Test
    @DisplayName("Identical habits use the most common band and lower-band tie rule")
    void majorityAndTie() {
        var low = student(5, "Low");
        var high = student(5, "High");
        assertEquals("High", DecisionTree.train(List.of(low, high, high)).predict(student(5, null)));
        assertEquals("Low", DecisionTree.train(List.of(low, high)).predict(student(5, null)));
    }

    @Test
    @DisplayName("Depth and minimum group size can prevent a split")
    void stoppingRules() {
        var rows = List.of(student(2, "Low"), student(3, "Low"), student(8, "High"));
        var zeroDepth = DecisionTree.train(rows, 6, 0, 2, true, new Random(42));
        var tooSmall = DecisionTree.train(rows, 6, 5, 4, true, new Random(42));
        assertEquals("Low", zeroDepth.predict(student(8, null)));
        assertEquals("Low", tooSmall.predict(student(8, null)));
    }

    private Student student(double study, String band) {
        return new Student(study, 2, 8, 2, 1, 2, band);
    }
}
