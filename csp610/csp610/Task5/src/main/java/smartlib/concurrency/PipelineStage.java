package smartlib.concurrency;

@FunctionalInterface
public interface PipelineStage {
    void process(ReturnRequest request) throws Exception;
}
