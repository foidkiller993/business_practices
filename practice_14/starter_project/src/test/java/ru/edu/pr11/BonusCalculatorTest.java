package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BonusCalculatorTest {

    @Test
    void standardKpiBelowHundredReturnsBaseRate() {
        EmployeePerformance p = new EmployeePerformance(100_000.0, 80.0, 4, 2);
        BonusCalculator calc = new BonusCalculator();
        double bonus = calc.calculate(p);
        assertEquals(5_000.0, bonus, 0.01);
    }

    @Test
    void exactHundredKpiReturnsElevatedRate() {
        EmployeePerformance p = new EmployeePerformance(100_000.0, 100.0, 4, 2);
        BonusCalculator calc = new BonusCalculator();
        double bonus = calc.calculate(p);
        assertEquals(15_000.0, bonus, 0.01);
    }

    @Test
    void bonusIncludesAllFactors() {
        EmployeePerformance p = new EmployeePerformance(100_000.0, 100.0, 5, 6);
        BonusCalculator calc = new BonusCalculator();
        assertEquals(22_000.0, calc.calculate(p), 0.01);
    }

    @ParameterizedTest
    @CsvSource({
            "0.0, 5000.0",
            "80.0, 5000.0",
            "99.99, 5000.0",
            "100.0, 15000.0"
    })
    void kpiBoundaryValues(double kpi, double expectedBonus) {
        BonusCalculator calc = new BonusCalculator();
        assertEquals(expectedBonus, calc.calculate(new EmployeePerformance(100_000.0, kpi, 4, 2)), 0.01);
    }

    @Test
    void negativeSalaryMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(-1.0, 80.0, 4, 2)));
    }

    @Test
    void negativeKpiMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, -0.1, 4, 2)));
    }

    @Test
    void kpiAboveMaxMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 100.01, 4, 2)));
    }

    @Test
    void ratingOutOfRangeMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 100.0, 0, 2)));
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 100.0, 6, 2)));
    }

    @Test
    void negativeYearsMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, -1)));
    }

    @Test
    void zeroSalaryAndExactTenureFiveBoundary() {
        BonusCalculator calc = new BonusCalculator();
        assertEquals(0.0, calc.calculate(new EmployeePerformance(0.0, 100.0, 5, 6)), 0.01);
        assertEquals(15_000.0, calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 5)), 0.01);
        assertEquals(17_000.0, calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 6)), 0.01);
    }

    // Вариант 10 (Часть Б): проверка независимости тестов (R4)
    @Test
    void addIndependenceTest() {
        BonusCalculator firstCalc = new BonusCalculator();
        BonusCalculator secondCalc = new BonusCalculator();

        double firstRun = firstCalc.calculate(new EmployeePerformance(100_000.0, 100.0, 5, 6));
        double secondRun = secondCalc.calculate(new EmployeePerformance(100_000.0, 50.0, 3, 1));
        double repeatedFirst = firstCalc.calculate(new EmployeePerformance(100_000.0, 100.0, 5, 6));

        assertEquals(22_000.0, firstRun, 0.01);
        assertEquals(5_000.0, secondRun, 0.01);
        assertEquals(firstRun, repeatedFirst, 0.01);
    }
}
