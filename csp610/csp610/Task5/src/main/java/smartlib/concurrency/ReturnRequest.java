package smartlib.concurrency;

import smartlib.domain.Loan;

import java.time.LocalDate;
import java.util.Optional;

public class ReturnRequest {

    public enum Stage {
        RECEIVED, FINE_CALCULATED, NOTIFIED, PERSISTED, COMPLETED, FAILED
    }

    private final String requestId;
    private final Loan loan;
    private final LocalDate returnDate;
    private volatile Stage stage;
    private volatile double fineAmount;
    private volatile String failureReason;

    public ReturnRequest(String requestId, Loan loan, LocalDate returnDate) {
        this.requestId = requestId;
        this.loan = loan;
        this.returnDate = returnDate;
        this.stage = Stage.RECEIVED;
    }

    public String getRequestId() { return requestId; }
    public Loan getLoan() { return loan; }
    public LocalDate getReturnDate() { return returnDate; }
    public Stage getStage() { return stage; }
    public double getFineAmount() { return fineAmount; }

    public Optional<String> getFailureReason() {
        return Optional.ofNullable(failureReason);
    }

    public void advanceTo(Stage nextStage) {
        this.stage = nextStage;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }

    public void fail(String reason) {
        this.failureReason = reason;
        this.stage = Stage.FAILED;
    }

    public boolean isFailed() {
        return stage == Stage.FAILED;
    }

    public boolean isCompleted() {
        return stage == Stage.COMPLETED;
    }

    @Override
    public String toString() {
        return "ReturnRequest{id='" + requestId + "', loan='" +
                loan.getLoanID() + "', stage=" + stage + "}";
    }
}
