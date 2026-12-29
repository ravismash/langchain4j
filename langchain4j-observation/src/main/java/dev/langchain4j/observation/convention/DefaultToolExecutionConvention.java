package dev.langchain4j.observation.convention;

import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.ERROR_TYPE;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.TOOL_CALL_ID;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.TOOL_DESCRIPTION;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.LowCardinalityValues.OPERATION_NAME;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.LowCardinalityValues.OUTCOME;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.LowCardinalityValues.TOOL_NAME;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.LowCardinalityValues.TOOL_TYPE;

import dev.langchain4j.Experimental;
import dev.langchain4j.observation.context.ToolExecutionObservationContext;
import io.micrometer.common.KeyValue;
import io.micrometer.common.KeyValues;
import org.jspecify.annotations.Nullable;

/**
 * Names and tags a tool execution following the
 * <a href="https://github.com/open-telemetry/semantic-conventions-genai/blob/main/docs/gen-ai/registry/spans/gen_ai.execute_tool.md">
 * OpenTelemetry GenAI execute_tool span</a>.
 * <p>
 * The tool arguments and result are opt-in attributes in the conventions (they can hold sensitive data), so they
 * are not recorded.
 */
@Experimental
public class DefaultToolExecutionConvention implements ToolExecutionConvention {

    public static final String OPERATION_VALUE_EXECUTE_TOOL = "execute_tool";
    static final String TOOL_TYPE_FUNCTION = "function";
    static final String UNKNOWN = "unknown";
    static final String ERROR_TYPE_OTHER = "_OTHER";
    private static final String OUTCOME_SUCCESS = "SUCCESS";
    private static final String OUTCOME_ERROR = "ERROR";

    public DefaultToolExecutionConvention() {}

    @Override
    public @Nullable String getName() {
        return "langchain4j.tool.execution";
    }

    /**
     * The span name is {@code execute_tool <tool name>}, as the conventions ask.
     */
    @Override
    public @Nullable String getContextualName(ToolExecutionObservationContext context) {
        return OPERATION_VALUE_EXECUTE_TOOL + " " + toolName(context);
    }

    @Override
    public KeyValues getLowCardinalityKeyValues(ToolExecutionObservationContext context) {
        return KeyValues.of(
                KeyValue.of(OPERATION_NAME, OPERATION_VALUE_EXECUTE_TOOL),
                KeyValue.of(TOOL_NAME, toolName(context)),
                KeyValue.of(TOOL_TYPE, TOOL_TYPE_FUNCTION),
                KeyValue.of(OUTCOME, context.isFailed() ? OUTCOME_ERROR : OUTCOME_SUCCESS));
    }

    @Override
    public KeyValues getHighCardinalityKeyValues(ToolExecutionObservationContext context) {
        KeyValues result = KeyValues.empty();
        String id = context.getRequest().id();
        if (id != null && !id.isBlank()) {
            result = result.and(KeyValue.of(TOOL_CALL_ID, id));
        }
        String description = context.getToolDescription();
        if (description != null && !description.isBlank()) {
            result = result.and(KeyValue.of(TOOL_DESCRIPTION, description));
        }
        if (context.isFailed()) {
            Throwable error = context.getToolError();
            result = result.and(
                    KeyValue.of(ERROR_TYPE, error != null ? error.getClass().getName() : ERROR_TYPE_OTHER));
        }
        return result;
    }

    private static String toolName(ToolExecutionObservationContext context) {
        String name = context.getRequest().name();
        return name == null || name.isBlank() ? UNKNOWN : name;
    }
}
