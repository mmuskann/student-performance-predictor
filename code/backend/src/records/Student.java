package records;

public class Student {

    public final int studentId;
    public final double studyHours;
    public final double extracurricularHours;
    public final double sleepHours;
    public final double socialHours;
    public final double physicalActivityHours;
    public final int stressLevel;
    public final String band;

    public Student(
            int studentId,
            double studyHours,
            double extracurricularHours,
            double sleepHours,
            double socialHours,
            double physicalActivityHours,
            int stressLevel,
            String band) {

        this.studentId = studentId;
        this.studyHours = studyHours;
        this.extracurricularHours = extracurricularHours;
        this.sleepHours = sleepHours;
        this.socialHours = socialHours;
        this.physicalActivityHours = physicalActivityHours;
        this.stressLevel = stressLevel;
        this.band = band;
    }

    public Student(
            double studyHours,
            double extracurricularHours,
            double sleepHours,
            double socialHours,
            double physicalActivityHours,
            int stressLevel,
            String band) {

        this(-1, studyHours, extracurricularHours,
             sleepHours, socialHours,
             physicalActivityHours, stressLevel, band);
    }
}
