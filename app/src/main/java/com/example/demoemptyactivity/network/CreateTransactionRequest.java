package com.example.demoemptyactivity.network;

public class CreateTransactionRequest {
    private String sourceAccountId;
    private String targetAccountNumber;
    private double amount;
    private String type;
    private String title;
    public static final int TYPE_TRANSFER = 0, TYPE_WITHDRAWAL = 1, TYPE_DEPOSIT = 2, TYPE_BLIH = 3;
    public CreateTransactionRequest(
            String sourceAccountId,
            String targetAccountNumber,
            double amount,
            String type,
            String title
    ) {
        this.sourceAccountId = sourceAccountId;
        this.targetAccountNumber = targetAccountNumber;
        this.amount = amount;
        this.type = type;
        this.title = title;
    }
}
