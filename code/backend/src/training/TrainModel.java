package training;

import dataset.StudentDataset;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import records.Student;

public class TrainModel {
    
    public static void main(String[] args) throws IOException {
        Path csvPath = Path.of("code/model/data/student_lifestyle_dataset.csv");

        try (Scanner dataFile = new Scanner(csvPath)) {
            StudentDataset dataset = new StudentDataset(dataFile);
            ArrayList<Student> students = dataset.getStudents();

            System.out.println("Loaded " + students.size() + " students.");

            if (!students.isEmpty()) {
                Student first = students.get(0);
                System.out.println("First student's study hours: " + first.studyHours);
                System.out.println("First student's stress level: " + first.stressLevel);
                System.out.println("First student's GPA band: " + first.band);
            }
        }
    }
}