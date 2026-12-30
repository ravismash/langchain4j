package dev.langchain4j.observation.convention;

import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.OPERATION_NAME;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.TOOL_CALL_ARGUMENTS;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.TOOL_CALL_ID;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.TOOL_CALL_RESULT;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.HighCardinalityValues.TOOL_DESCRIPTION;
import static dev.langchain4j.observation.convention.ToolExecutionDocumentation.LowCardinalityValues.ERROR_TYPE;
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
 * The tool arguments and result are opt-in attributes in the conventions, as they can hold sensitive data: they are
 * recorded only when asked for with {@link #DefaultToolExecutionConvention(boolean, boolean)}.
 * <p>
 * The timer is {@code gen_ai.execute_tool.duration}, tagged with {@code gen_ai.tool.name}, {@code gen_ai.tool.type},
 * {@code outcome} and {@code error.type}, as in the agentic module.
 */
@Experimental
public class DefaultToolExecutionConvention implements ToolExecutionConvention {

    public static final String OPERATION_VALUE_EXECUTE_TOOL = "execute_tool";
    static final String TOOL_TYPE_FUNCTION = "function";
    static final String UNKNOWN = "unknown";
    static final String ERROR_TYPE_OTHER = "_OTHER";
    static final String ERROR_TYPE_NONE = "none";
    private static final String OUTCOME_SUCCESS = "SUCCESS";
    private static final String OUTCOME_ERROR = "ERROR";

    private final boolean includeArguments;
    private final boolean includeResult;

    /**
     * Records neither the tool arguments nor its result.
     */
    public DefaultToolExecutionConvention() {
        this(false, false);
    }

    /**
     * @param includeArguments whether to record the arguments of the tool call as {@code gen_ai.tool.call.arguments}
     * @param includeResult    whether to record the result of the tool as {@code gen_ai.tool.call.result}
     */
    public DefaultToolExecutionConvention(boolean includeArguments, boolean includeResult) {
        this.includeArguments = includeArguments;
        this.includeResult = includeResult;
    }

    @Override
    public @Nullable String getName() {
        return "gen_ai.execute_tool.duration";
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
                KeyValue.of(TOOL_NAME, toolName(context)),
                KeyValue.of(TOOL_TYPE, TOOL_TYPE_FUNCTION),
                KeyValue.of(OUTCOME, context.isFailed() ? OUTCOME_ERROR : OUTCOME_SUCCESS),
                KeyValue.of(ERROR_TYPE, errorType(context)));
    }

    @Override
    public KeyValues getHighCardinalityKeyValues(ToolExecutionObservationContext context) {
        KeyValues result = KeyValues.of(KeyValue.of(OPERATION_NAME, OPERATION_VALUE_EXECUTE_TOOL));
        String id = context.getRequest().id();
        if (id != null && !id.isBlank()) {
            result = result.and(KeyValue.of(TOOL_CALL_ID, id));
        }
        String description = context.getToolDescription();
        if (description != null && !description.isBlank()) {
            result = result.and(KeyValue.of(TOOL_DESCRIPTION, description));
        }
        String arguments = context.getRequest().arguments();
        if (includeArguments && arguments != null) {
            result = result.and(KeyValue.of(TOOL_CALL_ARGUMENTS, arguments));
        }
        String toolResult = context.getToolResult();
        if (includeResult && toolResult != null) {
            result = result.and(KeyValue.of(TOOL_CALL_RESULT, toolResult));
        }
        return result;
    }

    private static String errorType(ToolExecutionObservationContext context) {
        if (!context.isFailed()) {
            return ERROR_TYPE_NONE;
        }
        Throwable error = context.getToolError();
        return error != null ? error.getClass().getName() : ERROR_TYPE_OTHER;
    }

    private static String toolName(ToolExecutionObservationContext context) {
        String name = context.getRequest().name();
        return name == null || name.isBlank() ? UNKNOWN : name;
    }
}
