package smartlib.concurrency;

import smartlib.domain.Member;

public class NotificationStage implements PipelineStage {

    public interface NotificationService {
        void sendReturnConfirmation(Member member, double fineAmount);
    }

    private final NotificationService notificationService;

    public NotificationStage(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void process(ReturnRequest request) throws Exception {
        if (request.isFailed()) return;

        Member member = request.getLoan().getMember();
        notificationService.sendReturnConfirmation(member, request.getFineAmount());
        request.advanceTo(ReturnRequest.Stage.NOTIFIED);
    }
}
