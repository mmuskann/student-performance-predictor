import dataset.StudentDataset;
import java.util.Scanner;
import models.RandomForest;
import records.Student;
import records.User;

// Test data for the Plan Refiner tests (Assignment 3, section 1.4).
public class PlanRefinerTestData {

    // Standard user U: 7.0, 2.0, 8.0, 3.0, 4.0, stress Moderate (1)
    static User userU() {
        return new User(7.0, 2.0, 8.0, 3.0, 4.0, 1);
    }

    // Closest next-band peer P1 from toy dataset T4
    static Student p1() {
        return new Student(101, 8.0, 2.0, 7.0, 3.0, 4.0, 2, "High");
    }

    // Toy dataset T4: P1, P2, P3 are High; M1 has U's habits but is Medium.
    static StudentDataset t4() {
        String csv = "Student_ID,Study_Hours_Per_Day,Extracurricular_Hours_Per_Day,Sleep_Hours_Per_Day,"
                + "Social_Hours_Per_Day,Physical_Activity_Hours_Per_Day,GPA,Stress_Level\n"
                + "101,8.0,2.0,7.0,3.0,4.0,3.70,High\n"
                + "102,9.0,1.0,7.0,3.0,4.0,3.80,High\n"
                + "103,10.0,0.0,7.0,3.0,4.0,3.90,Moderate\n"
                + "104,7.0,2.0,8.0,3.0,4.0,3.20,Moderate\n";
        return new StudentDataset(new Scanner(csv));
    }

    // Test-only forest: votes High when study hours are 7.5 or more, otherwise Medium.
    static class StudyForest extends RandomForest {
        StudyForest() {
            super(1);
        }

        @Override
        public String predict(User user) {
            return user.studyHours >= 7.5 ? "High" : "Medium";
        }
    }

    // Test-only forest: votes High only for P1's exact hours (8, 2, 7, 3, 4).
    static class OnlyPeerForest extends RandomForest {
        OnlyPeerForest() {
            super(1);
        }

        @Override
        public String predict(User user) {
            boolean isP1 = user.studyHours == 8.0 && user.extracurricularHours == 2.0
                    && user.sleepHours == 7.0 && user.socialHours == 3.0
                    && user.physicalActivityHours == 4.0;
            return isP1 ? "High" : "Medium";
        }
    }

    // Test-only forest: votes High when sleep hours are from 7 to 7.5.
    static class SleepForest extends RandomForest {
        SleepForest() {
            super(1);
        }

        @Override
        public String predict(User user) {
            return (user.sleepHours >= 7.0 && user.sleepHours <= 7.5) ? "High" : "Medium";
        }
    }

    // Test-only forest: votes High when study is 7.25 or more, or sleep is 7.75 or less.
    static class StudyOrSleepForest extends RandomForest {
        StudyOrSleepForest() {
            super(1);
        }

        @Override
        public String predict(User user) {
            return (user.studyHours >= 7.25 || user.sleepHours <= 7.75) ? "High" : "Medium";
        }
    }

    // Test-only forest: always votes for the same band.
    static class FixedForest extends RandomForest {
        private final String band;

        FixedForest(String band) {
            super(1);
            this.band = band;
        }

        @Override
        public String predict(User user) {
            return band;
        }
    }
}
