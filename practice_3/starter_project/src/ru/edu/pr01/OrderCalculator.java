package ru.edu.pr01;

import java.util.Locale;
import java.util.Scanner;

public class OrderCalculator {

    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 10_000;
    public static final double MIN_PRICE = 0.01;
    public static final double MAX_PRICE = 5_000_000.0;
    public static final double MIN_DISCOUNT = 0.0;
    public static final double MAX_DISCOUNT = 30.0;
    public static final double VAT_RATE = 20.0;

    // Индивидуальная часть (25T1010 -> 10 % 8 + 1 = 3): порог бесплатной обработки 20 000 руб.
    public static final double FREE_PROCESSING_THRESHOLD = 20_000.0;
    public static final double PROCESSING_FEE = 500.0;

    public static boolean checkInputRanges(int quantity, double unitPrice, double discountPercent) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            return false;
        }
        if (unitPrice < MIN_PRICE || unitPrice > MAX_PRICE) {
            return false;
        }
        if (discountPercent < MIN_DISCOUNT || discountPercent > MAX_DISCOUNT) {
            return false;
        }
        return true;
    }

    public static double computeBaseAmount(int quantity, double unitPrice) {
        return quantity * unitPrice;
    }

    public static double computeDiscountAmount(double baseAmount, double discountPercent) {
        return baseAmount * (discountPercent / 100.0);
    }

    public static double computeVatAmount(double discountedAmount) {
        return discountedAmount * (VAT_RATE / 100.0);
    }

    public static double computeProcessingFee(double discountedAmount) {
        if (discountedAmount >= FREE_PROCESSING_THRESHOLD) {
            return 0.0;
        }
        return PROCESSING_FEE;
    }

    public static double computeFinalTotal(int quantity, double unitPrice, double discountPercent) {
        if (!checkInputRanges(quantity, unitPrice, discountPercent)) {
            throw new IllegalArgumentException("Параметры заказа выходят за допустимые пределы");
        }
        double base = computeBaseAmount(quantity, unitPrice);
        double discount = computeDiscountAmount(base, discountPercent);
        double afterDiscount = base - discount;
        double vat = computeVatAmount(afterDiscount);
        return afterDiscount + vat;
    }

    public static double computeFinalTotalWithProcessing(int quantity, double unitPrice, double discountPercent) {
        if (!checkInputRanges(quantity, unitPrice, discountPercent)) {
            throw new IllegalArgumentException("Параметры заказа выходят за допустимые пределы");
        }
        double base = computeBaseAmount(quantity, unitPrice);
        double afterDiscount = base - computeDiscountAmount(base, discountPercent);
        double vat = computeVatAmount(afterDiscount);
        double fee = computeProcessingFee(afterDiscount);
        return afterDiscount + vat + fee;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        System.out.println("=== Калькулятор заказа отдела закупок ===");
        System.out.print("Количество единиц (1..10000): ");
        if (!scanner.hasNextInt()) {
            System.out.println("Ошибка ввода: количество должно быть целым числом.");
            return;
        }
        int qty = scanner.nextInt();

        System.out.print("Цена за единицу (0.01..5000000.00): ");
        if (!scanner.hasNextDouble()) {
            System.out.println("Ошибка ввода: цена должна быть числом.");
            return;
        }
        double price = scanner.nextDouble();

        System.out.print("Скидка в процентах (0..30): ");
        if (!scanner.hasNextDouble()) {
            System.out.println("Ошибка ввода: скидка должна быть числом.");
            return;
        }
        double discount = scanner.nextDouble();

        if (!checkInputRanges(qty, price, discount)) {
            System.out.println("Ошибка: одно или несколько значений не попадают в допустимый диапазон.");
            return;
        }

        double base = computeBaseAmount(qty, price);
        double discSum = computeDiscountAmount(base, discount);
        double afterDisc = base - discSum;
        double vat = computeVatAmount(afterDisc);
        double fee = computeProcessingFee(afterDisc);
        double total = afterDisc + vat + fee;

        System.out.printf(Locale.US, "Базовая сумма:       %.2f руб.%n", base);
        System.out.printf(Locale.US, "Скидка (%.1f%%):       %.2f руб.%n", discount, discSum);
        System.out.printf(Locale.US, "После скидки:        %.2f руб.%n", afterDisc);
        System.out.printf(Locale.US, "НДС (%.1f%%):          %.2f руб.%n", VAT_RATE, vat);
        System.out.printf(Locale.US, "Обработка заказа:    %.2f руб.%n", fee);
        System.out.printf(Locale.US, "Итого к оплате:      %.2f руб.%n", total);
    }
}
