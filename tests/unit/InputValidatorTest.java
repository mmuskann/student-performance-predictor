package unit;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import server.InputValidator;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {
    private Map<String, String> fields(String study) {
        return new HashMap<>(Map.of("studyHours", study, "extracurricularHours", "2",
                "sleepHours", "8", "socialHours", "3", "physicalActivityHours", "4", "stressLevel", "1"));
    }

    @Test
    @DisplayName("Accept regular values and read the hours and stress")
    void normalValues() {
        var student = InputValidator.validate(fields("6.5"));
        assertEquals(6.5, student.studyHours);
        assertEquals(8, student.sleepHours);
        assertEquals(1, student.stressLevel);
        assertNull(student.band);
    }

    @Test
    @DisplayName("Accept zero and exactly 24 total hours")
    void validBoundaries() {
        assertEquals(0, InputValidator.validate(fields("0")).studyHours);
        assertEquals(7, InputValidator.validate(fields("7")).studyHours);
        var singleActivity = Map.of("studyHours", "24", "extracurricularHours", "0",
                "sleepHours", "0", "socialHours", "0", "physicalActivityHours", "0", "stressLevel", "0");
        assertEquals(24, InputValidator.validate(singleActivity).studyHours);
    }

    @Test
    @DisplayName("Reject a routine with no activity hours")
    void totalIsZero() {
        var allZero = Map.of("studyHours", "0", "extracurricularHours", "0",
                "sleepHours", "0", "socialHours", "0", "physicalActivityHours", "0", "stressLevel", "0");
        var error = assertThrows(IllegalArgumentException.class, () -> InputValidator.validate(allZero));
        assertTrue(error.getMessage().contains("at least one activity"));
    }

    @Test
    @DisplayName("Reject a total just above 24 hours")
    void totalTooHigh() {
        var error = assertThrows(IllegalArgumentException.class, () -> InputValidator.validate(fields("7.1")));
        assertTrue(error.getMessage().contains("add up to 24"));
    }

    @Test
    @DisplayName("Reject individual hours outside 0 to 24")
    void invalidHours() {
        for (String value : new String[] {"-0.1", "24.1"}) {
            var error = assertThrows(IllegalArgumentException.class, () -> InputValidator.validate(fields(value)));
            assertTrue(error.getMessage().contains("between 0 and 24"));
        }
    }

    @Test
    @DisplayName("Reject blank, missing, nonnumeric, or nonfinite hours")
    void malformedHours() {
        for (String value : new String[] {"", "seven", "NaN", "Infinity"}) {
            assertThrows(IllegalArgumentException.class, () -> InputValidator.validate(fields(value)), value);
        }
        Map<String, String> missing = fields("6");
        missing.remove("sleepHours");
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validate(missing));
    }

    @Test
    @DisplayName("Reject an unknown stress option")
    void invalidStress() {
        Map<String, String> values = fields("6");
        values.put("stressLevel", "3");
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validate(values));
    }
}
