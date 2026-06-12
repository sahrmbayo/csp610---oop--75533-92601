package smartlib.concurrency;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReturnProcessor implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(ReturnProcessor.class.getName());

    private final ReturnRequest request;
    private final List<PipelineStage> stages;

    public ReturnProcessor(ReturnRequest request, List<PipelineStage> stages) {
        this.request = request;
        this.stages = List.copyOf(stages);
    }

    @Override
    public void run() {
        for (PipelineStage stage : stages) {
            if (request.isFailed()) break;
            try {
                stage.process(request);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Stage failed for request: " + request.getRequestId(), e);
                request.fail(e.getMessage());
                break;
            }
        }

        if (!request.isFailed()) {
            request.advanceTo(ReturnRequest.Stage.COMPLETED);
        }
    }
}
