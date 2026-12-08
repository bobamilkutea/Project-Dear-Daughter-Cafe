package com.deardaughtercafe.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailySales {
    private LocalDate date;
    private BigDecimal total;
    private int transactionCount;

    public DailySales(LocalDate date, BigDecimal total, int transactionCount) {
        this.date = date;
        this.total = total;
        this.transactionCount = transactionCount;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public int getTransactionCount() {
        return transactionCount;
    }
}
