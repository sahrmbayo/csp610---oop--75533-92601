package smartlib.concurrency;

import smartlib.domain.Loan;
import smartlib.domain.MembershipType;

public class FineCalculationStage implements PipelineStage {

    private static final double DAILY_FINE_RATE = 0.50;

    @Override
    public void process(ReturnRequest request) throws Exception {
        if (request.isFailed()) return;

        Loan loan = request.getLoan();
        loan.markReturned(request.getReturnDate());

        long overdueDays = loan.getDaysOverdue();
        double fine = overdueDays > 0 ? overdueDays * DAILY_FINE_RATE : 0.0;

        request.setFineAmount(fine);
        request.advanceTo(ReturnRequest.Stage.FINE_CALCULATED);
    }
}
