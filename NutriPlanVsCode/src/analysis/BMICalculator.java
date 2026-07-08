package analysis;

public class BMICalculator {
    public static double calculateBMI(double weightKg, double heightCm) {
        double heightM = heightCm / 100.0;
        double r= weightKg / (heightM * heightM);
        return r;
    }
    public static String getCategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        else if (bmi < 25) return "Normal";
        else if (bmi < 30) return "Overweight";
        else return "Obese";
    }
    public static String getColorCode(double bmi) {
        if (bmi < 18.5) return "#FF9800";
        else if (bmi < 25) return "#4CAF50";
        else if (bmi < 30) return "#FF9800";
        else return "#F44336";
    }
}