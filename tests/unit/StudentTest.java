package unit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import records.Student;

import static org.junit.jupiter.api.Assertions.*;

class StudentTest {
    @Test
    @DisplayName("A dataset student keeps the ID, five habits, stress, and band")
    void datasetStudent() {
        Student student = new Student(42, 7, 2, 8, 3, 4, 1, "High");
        assertEquals(42, student.studentId);
        assertEquals(1, student.stressLevel);
        assertEquals("High", student.band);
        assertArrayEquals(new double[] {7, 2, 8, 3, 4}, new double[] {student.studyHours,
                student.extracurricularHours, student.sleepHours, student.socialHours, student.physicalActivityHours});
    }

}
