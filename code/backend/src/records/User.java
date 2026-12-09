package records;

// The person using the app: the five habit hours they typed, their stress level,
// and the band the forest predicted for them.
public class User {
    public final double studyHours;
    public final double extracurricularHours;
    public final double sleepHours;
    public final double socialHours;
    public final double physicalActivityHours;
    public final int stressLevel;          // Low 0, Moderate 1, High 2
    public String predictedBand;           // set after the forest predicts

    public User(
            double studyHours,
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
    }
}
