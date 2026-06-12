package smartlib.modern;

import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;

/**
 * Models the result of a loan operation using a sealed interface.
 */
public sealed interface LoanResult
        permits LoanResult.Success,
        LoanResult.InsufficientCopies,
        LoanResult.MemberSuspended,
        LoanResult.FineExceeded {

    /**
     * Successful loan creation.
     */
    record Success(Loan loan) implements LoanResult {
    }

    /**
     * No available copies of the requested book.
     */
    record InsufficientCopies(Book book, int requested, int available) implements LoanResult {
    }

    /**
     * Member account is suspended.
     */
    record MemberSuspended(Member member, String reason) implements LoanResult {
    }

    /**
     * Member has exceeded the fine threshold.
     */
    record FineExceeded(Member member, double outstandingFine, double threshold) implements LoanResult {
    }
}