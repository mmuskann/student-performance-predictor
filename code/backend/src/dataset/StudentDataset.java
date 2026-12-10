package dataset;

import java.util.ArrayList;
import java.util.Scanner;
import records.Student;

public class StudentDataset {

    private final ArrayList<Student> students = new ArrayList<>();

    public StudentDataset(Scanner dataFile) {

        dataFile.nextLine(); 

        while (dataFile.hasNextLine()) {
            String[] columns = dataFile.nextLine().split(",");
            int studentId = Integer.parseInt(columns[0].trim());

            
            double studyHours = Double.parseDouble(columns[1]);
            double extracurricularHours = Double.parseDouble(columns[2]);
            double sleepHours = Double.parseDouble(columns[3]);
            double socialHours = Double.parseDouble(columns[4]);
            double physicalActivityHours = Double.parseDouble(columns[5]);
            double gpa = Double.parseDouble(columns[6]);
            int stressLevel = encodeStress(columns[7].trim());

            students.add(new Student(studentId, studyHours, extracurricularHours, 
            sleepHours, socialHours, physicalActivityHours, stressLevel,toBand(gpa)));
        }
    }

    private String toBand(double gpa) {
        if (gpa < 2.5) {
            return "Low";
        }
        if (gpa < 3.5) {
            return "Medium";
        }
        return "High";
    }

    private int encodeStress(String stress) {
        switch (stress) {
            case "Low":
                return 0;
            case "Moderate":
                return 1;
            case "High":
                return 2;
            default:
                throw new IllegalArgumentException("Unknown stress level: " + stress);
        }
    }

    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }
}
