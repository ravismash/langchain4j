package dev.langchain4j.observation.context;

import dev.langchain4j.Experimental;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import io.micrometer.observation.Observation;
import org.jspecify.annotations.Nullable;

/**
 * The {@link Observation.Context} of one tool execution.
 */
@Experimental
public class ToolExecutionObservationContext extends Observation.Context {

    private final ToolExecutionRequest request;
    private final @Nullable String toolDescription;
    private @Nullable Throwable toolError;
    private @Nullable String toolResult;
    private boolean failed;

    public ToolExecutionObservationContext(ToolExecutionRequest request, @Nullable String toolDescription) {
        this.request = request;
        this.toolDescription = toolDescription;
    }

    public ToolExecutionRequest getRequest() {
        return request;
    }

    public @Nullable String getToolDescription() {
        return toolDescription;
    }

    /**
     * Whether the tool execution failed, also when its error was sent to the LLM instead of being thrown.
     */
    public boolean isFailed() {
        return failed;
    }

    public void setFailed(boolean failed) {
        this.failed = failed;
    }

    /**
     * The result of the tool as sent to the LLM, or {@code null} when it has none yet.
     */
    public @Nullable String getToolResult() {
        return toolResult;
    }

    public void setToolResult(@Nullable String toolResult) {
        this.toolResult = toolResult;
    }

    public @Nullable Throwable getToolError() {
        return toolError;
    }

    public void setToolError(@Nullable Throwable toolError) {
        this.toolError = toolError;
        if (toolError != null) {
            this.failed = true;
        }
    }
}
