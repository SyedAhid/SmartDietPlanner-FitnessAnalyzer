package analysis;
import model.UserProfile;

public class FitnessAnalyzer {
    public static String analyzeFitness(UserProfile profile) {
        double bmi = profile.getBmi();
        int age = profile.getAge();
        
        if (bmi < 18.5) return "Low weight – focus on strength training and balanced nutrition.";
        else if (bmi < 25) return "Excellent – maintain with regular cardio and resistance training.";
        else if (bmi < 30) return "Moderate – increase daily activity and adjust diet.";
        else return "Needs improvement – consult a specialist and start with low-impact exercises.";
    }
    
    public static String getRecommendation(UserProfile profile) {
        double bmi = profile.getBmi();
        if (bmi < 18.5) return "Increase calorie intake with nutrient-dense foods.";
        else if (bmi < 25) return "Maintain balanced diet and exercise 3-5 times a week.";
        else if (bmi < 30) return "Reduce processed foods, increase fiber and protein.";
        else return "Medical supervision advised. Start walking and portion control.";
    }
}