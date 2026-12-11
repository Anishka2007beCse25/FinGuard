
public class Transaction implements Comparable<Transaction> {

    private int transactionId;
    private Integer fromAccountId;
    private Integer toAccountId;
    private String transactionType;
    private double amount;
    private String status;
    private String transactionDate;

    public Transaction(int transactionId, Integer fromAccountId,
                       Integer toAccountId, String transactionType,
                       double amount, String status,
                       String transactionDate) {

        this.transactionId = transactionId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.status = status;
        this.transactionDate = transactionDate;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public Integer getFromAccountId() {
        return fromAccountId;
    }

    public Integer getToAccountId() {
        return toAccountId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    @Override
    public int compareTo(Transaction other) {
        return Integer.compare(
            this.transactionId,
            other.transactionId
        );
    }

}
