package unit;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import records.Student;
import tree.RandomForest;

import static org.junit.jupiter.api.Assertions.*;

class RandomForestTest {
    @Test
    @DisplayName("The majority of tree votes wins")
    void majorityVote() {
        var students = List.of(student("Low"), student("High"));
        var forest = RandomForest.train(students, 3, 6, fixedRandom(0, 0, 1, 1, 1, 1));
        assertEquals("High", forest.predict(student(null)));
    }

    @Test
    @DisplayName("Ties go to the lower band")
    void tiedVote() {
        var students = List.of(student("Low"), student("Medium"), student("High"));
        var twoTrees = RandomForest.train(students, 2, 6, fixedRandom(1, 1, 1, 2, 2, 2));
        var threeTrees = RandomForest.train(students, 3, 6, fixedRandom(0, 0, 0, 1, 1, 1, 2, 2, 2));
        assertEquals("Medium", twoTrees.predict(student(null)));
        assertEquals("Low", threeTrees.predict(student(null)));
    }

    @Test
    @DisplayName("Bootstrap sampling can draw the same student more than once")
    void samplingWithReplacement() {
        var students = List.of(student("Low"), student("Low"), student("High"));
        var forest = RandomForest.train(students, 1, 6, fixedRandom(2, 2, 2));
        assertEquals("High", forest.predict(student(null)));
    }

    @Test
    @DisplayName("A forest with 100 trees can make a prediction")
    void hundredTrees() {
        AtomicInteger samples = new AtomicInteger();
        Random sampling = new Random(42) {
            @Override
            public int nextInt(int bound) {
                samples.incrementAndGet();
                return super.nextInt(bound);
            }
        };
        var forest = RandomForest.train(List.of(student("Medium")), 100, 6, sampling);
        assertEquals(100, samples.get());
        assertEquals("Medium", forest.predict(student(null)));
    }

    @Test
    @DisplayName("An empty training set or zero trees is rejected")
    void invalidForest() {
        assertThrows(IllegalArgumentException.class, () -> RandomForest.train(List.of(), 1, 6));
        assertThrows(IllegalArgumentException.class, () -> RandomForest.train(List.of(student("Low")), 0, 6));
    }

    private Student student(String band) {
        return new Student(5, 2, 8, 2, 1, 2, band);
    }

    private Random fixedRandom(int... indexes) {
        return new Random() {
            private int position = 0;

            @Override
            public int nextInt(int bound) {
                return indexes[position++];
            }
        };
    }
}
