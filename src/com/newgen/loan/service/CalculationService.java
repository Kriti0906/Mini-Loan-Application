package com.newgen.loan.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Calculations
public class CalculationService {

    // EMI
    public static double calculateEMI(double principal, double annualRate, int tenureMonths) {
        if (principal <= 0 || tenureMonths <= 0 || annualRate <= 0) {
            return 0.0;
        }

        double monthlyRate = annualRate / 12.0 / 100.0;
        double factor = Math.pow(1.0 + monthlyRate, tenureMonths);
        double emi = principal * monthlyRate * factor / (factor - 1.0);

        BigDecimal bd = BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    // FOIR
    public static double calculateFOIR(double monthlyIncome, double existingObligations, double emi) {
        if (monthlyIncome <= 0) {
            return 999.99; 

        double totalObligations = existingObligations + emi;
        double foir = (totalObligations / monthlyIncome) * 100.0;

        BigDecimal bd = BigDecimal.valueOf(foir).setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public static String formatCurrency(double amount) {
        BigDecimal bd = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
        boolean negative = bd.signum() < 0;
        String[] parts = bd.abs().toPlainString().split("\\.");
        String intPart = parts[0];
        String decPart = parts[1];

        String formatted;
        if (intPart.length() <= 3) {
            formatted = intPart;
        } else {
            String lastThree = intPart.substring(intPart.length() - 3);
            String remaining = intPart.substring(0, intPart.length() - 3);
            StringBuilder grouped = new StringBuilder();
            int len = remaining.length();
            for (int i = 0; i < len; i++) {
                grouped.append(remaining.charAt(i));
                int fromRight = len - 1 - i;
                if (fromRight > 0 && fromRight % 2 == 0) {
                    grouped.append(',');
                }
            }
            formatted = grouped + "," + lastThree;
        }

        return (negative ? "-INR " : "INR ") + formatted + "." + decPart;
    }
}
