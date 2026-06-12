package smartlib.concurrency;

import smartlib.domain.Loan;

public class PersistenceStage implements PipelineStage {

    public interface LoanRepository {
        void save(Loan loan, double fineAmount);
    }

    private final LoanRepository loanRepository;

    public PersistenceStage(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    @Override
    public void process(ReturnRequest request) throws Exception {
        if (request.isFailed()) return;

        loanRepository.save(request.getLoan(), request.getFineAmount());
        request.advanceTo(ReturnRequest.Stage.PERSISTED);
    }
}
