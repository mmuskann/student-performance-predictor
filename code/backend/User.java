public class User {
    private double studyHours;
    private double extracurricularHours;
    private double sleepHours;
    private double socialHours;
    private double physicalActivityHours;
    private int stressLevel;
    private String predictedBand;

    public User(double studyHours,
            double extracurricularHours,
            double sleepHours,
            double socialHours,
            double physicalActivityHours,
            int stressLevel) {
        this.studyHours = studyHours;
        this.extracurricularHours = extracurricularHours;
        this.sleepHours = sleepHours;
        this.socialHours = socialHours;
        this.physicalActivityHours = physicalActivityHours;
        this.stressLevel = stressLevel;
    };
}
    