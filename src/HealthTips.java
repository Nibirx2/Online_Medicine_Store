import java.util.Random;

public class HealthTips {
    public static void showRandomTip() {
        String[] tips = {
                "💧 Stay hydrated and drink 8 glasses of water a day.",
                "🧼 Wash your hands before taking any medicine.",
                "⏰ Take your antibiotics at the same time daily.",
                "😴 Get at least 7-8 hours of sleep.",
                "🍎 Eat fresh fruits and vegetables daily.",
                "🚶‍♂️ Walk for at least 30 minutes every day.",
                "🩺 Follow the dosage exactly as prescribed by your doctor."
        };
        Random rand = new Random();
        int index = rand.nextInt(tips.length);
        System.out.println("\n💡 Health Tip: " + tips[index]);
    }
}

