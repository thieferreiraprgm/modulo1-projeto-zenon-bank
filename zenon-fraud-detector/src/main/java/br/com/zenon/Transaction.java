package br.com.zenon;

import br.com.zenon.enums.TransactionType;

import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(
        int step,
        TransactionType type,
        BigDecimal amount,
        TransactionCustomer origin,
        TransactionCustomer destination,
        boolean isFraud,
        boolean isFlaggedFraud
) {
    public Transaction{
        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(destination);

        if(step <= 0) throw new IllegalArgumentException("O valor do step deve ser maior que zero: " + step);
        if(amount.signum() < 0) throw new IllegalArgumentException("O valor do amount deve ser maior ou igual a 0: " + amount);
    }

    @Override
    public String toString() {
        return "step: " + step + "," +
                "type: " + type + "," +
                "amount: " + amount + "," +
                "nameOrig: " + origin.name() + "," +
                "oldbalanceOrg: " + origin.oldBalance() + "," +
                "newbalanceOrig: " + origin.newBalance() + "," +
                "nameDest: " + destination.name() + "," +
                "oldbalanceDest: " + destination.oldBalance() + "," +
                "newbalanceDest: " + destination.newBalance() + "," +
                "isFraud: " + (isFraud ? 1 : 0) + "," +
                "isFlaggedFraud: " + (isFlaggedFraud ? 1 : 0);
    }
}
