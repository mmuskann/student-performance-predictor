package unit;

import dataset.StudentDataset;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import records.Student;

import static org.junit.jupiter.api.Assertions.*;

class StudentDatasetTest {
    private static final String HEADER = "ID,Study,Extra,Sleep,Social,Physical,GPA,Stress\n";

    @Test
    @DisplayName("Read the CSV habits, stress, and bands")
    void loadFixture() throws Exception {
        try (Scanner csv = new Scanner(Path.of("tests/fixtures/students-test.csv"))) {
            var students = new StudentDataset(csv).getStudents();
            assertEquals(3, students.size());
            Student student = students.get(0);
            assertArrayEquals(new double[] {3.5, 1.5, 8, 2.5, 4}, new double[] {student.studyHours,
                    student.extracurricularHours, student.sleepHours, student.socialHours, student.physicalActivityHours});
            assertEquals(List.of(0, 1, 2), students.stream().map(record -> record.stressLevel).toList());
            assertEquals(List.of("Low", "Low", "High"), students.stream().map(record -> record.band).toList());
        }
    }

    @Test
    @DisplayName("Place 2.99 in Low and 3.00 in Medium")
    void lowBoundary() {
        assertEquals("Low", StudentDataset.toBand(2.99));
        assertEquals("Medium", StudentDataset.toBand(3.00));
    }

    @Test
    @DisplayName("Place 3.39 in Medium and 3.40 in High")
    void highBoundary() {
        assertEquals("Medium", StudentDataset.toBand(3.39));
        assertEquals("High", StudentDataset.toBand(3.40));
    }

    @Test
    @DisplayName("Skip records with a missing required habit or GPA")
    void skipIncompleteRecords() {
        String rows = "1,7,2,8,,4,3.40,Low\n"
                + "2,7,2,8,3,4,,Low\n"
                + "3,7,2,8,3,4,3.40,Low\n";
        try (Scanner csv = new Scanner(HEADER + rows)) {
            var students = new StudentDataset(csv).getStudents();
            assertEquals(1, students.size());
            assertEquals(3, students.get(0).studentId);
        }
    }

    @Test
    @DisplayName("Load no records from a header-only file")
    void headerOnly() {
        try (Scanner csv = new Scanner(HEADER)) {
            assertTrue(new StudentDataset(csv).getStudents().isEmpty());
        }
    }
}
