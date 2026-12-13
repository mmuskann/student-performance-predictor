package server;

import java.util.Map;
import records.Student;

public final class InputValidator {
    private InputValidator() {}

    public static Student validate(Map<String, String> fields) {
        double study = readHours(fields, "studyHours");
        double extracurricular = readHours(fields, "extracurricularHours");
        double sleep = readHours(fields, "sleepHours");
        double social = readHours(fields, "socialHours");
        double physical = readHours(fields, "physicalActivityHours");

        double totalHours = study + extracurricular + sleep + social + physical;
        if (totalHours == 0) {
            throw new IllegalArgumentException("Enter more than 0 hours for at least one activity.");
        }
        if (totalHours - 24 > 1e-12) {
            throw new IllegalArgumentException("Your five activities must add up to 24 hours or less.");
        }

        String stress = fields.getOrDefault("stressLevel", "");
        if (!stress.equals("0") && !stress.equals("1") && !stress.equals("2")) {
            throw new IllegalArgumentException("Select a valid stress level.");
        }

        return new Student(study, extracurricular, sleep, social, physical,
                Integer.parseInt(stress), null);
    }

    private static double readHours(Map<String, String> fields, String name) {
        double hours;
        try {
            hours = Double.parseDouble(fields.getOrDefault(name, ""));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a number for each activity.");
        }

        if (!Double.isFinite(hours) || hours < 0 || hours > 24) {
            throw new IllegalArgumentException("Each activity must be between 0 and 24 hours.");
        }

        return hours;
    }
}
