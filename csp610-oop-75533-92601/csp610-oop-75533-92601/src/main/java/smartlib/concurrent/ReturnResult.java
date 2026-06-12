package smartlib.concurrent;

import smartlib.domain.Loan;

public record ReturnResult(
        String loanID,
        Loan loan,
        Throwable error
) {
    public boolean success() {
        return error == null;
    }

    public static ReturnResult successful(Loan loan) {
        return new ReturnResult(loan.loanID(), loan, null);
    }

    public static ReturnResult failed(String loanID, Throwable error) {
        return new ReturnResult(loanID, null, error);
    }
}