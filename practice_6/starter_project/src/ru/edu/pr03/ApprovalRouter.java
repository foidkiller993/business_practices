package ru.edu.pr03;

public class ApprovalRouter {

    public static final long FINANCE_LIMIT = 500_000L;

    public ApprovalRoute route(long amount, boolean urgent, RiskLevel risk, boolean containsPersonalData) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be >= 0, got " + amount);
        }
        if (risk == null) {
            throw new IllegalArgumentException("risk is null");
        }

        if (isSecurityReviewRequired(risk, containsPersonalData)) {
            return ApprovalRoute.SECURITY_REVIEW;
        }
        if (isDirectorReviewRequired(risk)) {
            return ApprovalRoute.DIRECTOR_REVIEW;
        }
        if (isFinanceReviewRequired(amount)) {
            return ApprovalRoute.FINANCE_REVIEW;
        }
        if (isFastTrackEligible(amount, urgent)) {
            return ApprovalRoute.FAST_TRACK;
        }
        return ApprovalRoute.STANDARD;
    }

    private boolean isSecurityReviewRequired(RiskLevel risk, boolean containsPersonalData) {
        // R1 + Вариант 10 (Часть А): персональные данные или уровень CRITICAL
        return containsPersonalData || risk == RiskLevel.CRITICAL;
    }

    private boolean isDirectorReviewRequired(RiskLevel risk) {
        return risk == RiskLevel.HIGH;
    }

    private boolean isFinanceReviewRequired(long amount) {
        return amount >= FINANCE_LIMIT;
    }

    private boolean isFastTrackEligible(long amount, boolean urgent) {
        return urgent && amount < FINANCE_LIMIT;
    }

    // Вариант 10 (Часть Б): надбавка 100% (x 2.0) при уровне CRITICAL
    public double addCriticalPay(long amount, RiskLevel risk, double rate) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be >= 0, got " + amount);
        }
        if (risk == null) {
            throw new IllegalArgumentException("risk is null");
        }
        if (rate < 0) {
            throw new IllegalArgumentException("rate must be >= 0, got " + rate);
        }
        if (risk == RiskLevel.CRITICAL) {
            return amount * rate * 2.0;
        }
        return amount * rate;
    }
}
