package ru.edu.pr11;

public class BonusCalculator {

    // Вариант 10 (Часть А): повышенный коэффициент 0.15 начисляется только при kpi == 100
    public static final double HIGH_KPI_THRESHOLD = 100.0;

    public double calculate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("R2: employee performance must not be null");
        }
        if (p.salary() < 0) {
            throw new IllegalArgumentException("R2: salary must be >= 0");
        }
        if (p.kpiPercent() < 0 || p.kpiPercent() > 100) {
            throw new IllegalArgumentException("R2: kpiPercent must be in [0, 100]");
        }
        if (p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("R2: rating must be in [1, 5]");
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("R2: years must be >= 0");
        }

        double kpiCoeff = (p.kpiPercent() >= HIGH_KPI_THRESHOLD) ? 0.15 : 0.05;
        double ratingBonus = (p.rating() == 5) ? 0.05 : 0.0;
        double tenureBonus = (p.years() > 5) ? 0.02 : 0.0;

        return p.salary() * (kpiCoeff + ratingBonus + tenureBonus);
    }
}
