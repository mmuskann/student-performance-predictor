package unit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import records.Student;

import static org.junit.jupiter.api.Assertions.*;

// The app represents a user with the Student constructor that takes no dataset ID.
class UserTest {
    @Test
    @DisplayName("A website user keeps their five entered habits and stress")
    void websiteUserHabits() {
        Student user = new Student(6, 1, 8, 2, 3, 2, null);
        assertEquals(2, user.stressLevel);
        assertArrayEquals(new double[] {6, 1, 8, 2, 3}, new double[] {user.studyHours,
                user.extracurricularHours, user.sleepHours, user.socialHours, user.physicalActivityHours});
    }

    @Test
    @DisplayName("A website user starts without a dataset ID or a known band")
    void websiteUserBeforePrediction() {
        Student user = new Student(6, 1, 8, 2, 3, 2, null);
        assertEquals(-1, user.studentId);
        assertNull(user.band);
    }
}
