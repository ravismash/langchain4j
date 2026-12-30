package dev.langchain4j.observation.convention;

import static org.assertj.core.api.Assertions.assertThat;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.observation.context.ToolExecutionObservationContext;
import io.micrometer.common.KeyValue;
import io.micrometer.common.KeyValues;
import org.junit.jupiter.api.Test;

class DefaultToolExecutionConventionTest {

    private final DefaultToolExecutionConvention convention = new DefaultToolExecutionConvention();

    @Test
    void should_name_the_span_after_the_operation_and_the_tool() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", "Gets the weather");

        assertThat(convention.getName()).isEqualTo("gen_ai.execute_tool.duration");
        assertThat(convention.getContextualName(context)).isEqualTo("execute_tool getWeather");
    }

    @Test
    void should_add_genai_tool_attributes() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", "Gets the weather");

        assertThat(convention.getLowCardinalityKeyValues(context))
                .containsExactlyInAnyOrder(
                        KeyValue.of("gen_ai.tool.name", "getWeather"),
                        KeyValue.of("gen_ai.tool.type", "function"),
                        KeyValue.of("outcome", "SUCCESS"),
                        KeyValue.of("error.type", "none"));
        assertThat(convention.getHighCardinalityKeyValues(context))
                .containsExactlyInAnyOrder(
                        KeyValue.of("gen_ai.operation.name", "execute_tool"),
                        KeyValue.of("gen_ai.tool.call.id", "call_1"),
                        KeyValue.of("gen_ai.tool.description", "Gets the weather"));
    }

    @Test
    void should_keep_the_same_timer_tags_on_error() {
        ToolExecutionObservationContext ok = context("call_1", "getWeather", null);
        ToolExecutionObservationContext failed = context("call_2", "getWeather", null);
        failed.setToolError(new IllegalArgumentException("bad city"));

        assertThat(keys(convention.getLowCardinalityKeyValues(failed)))
                .isEqualTo(keys(convention.getLowCardinalityKeyValues(ok)));
        assertThat(convention.getLowCardinalityKeyValues(failed))
                .contains(
                        KeyValue.of("outcome", "ERROR"),
                        KeyValue.of("error.type", "java.lang.IllegalArgumentException"));
    }

    @Test
    void should_use_other_as_error_type_when_the_error_was_sent_to_the_llm() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", null);
        context.setFailed(true);

        assertThat(convention.getLowCardinalityKeyValues(context)).contains(KeyValue.of("error.type", "_OTHER"));
    }

    @Test
    void should_skip_missing_call_id_and_description() {
        ToolExecutionObservationContext context = context(null, "getWeather", " ");

        assertThat(convention.getHighCardinalityKeyValues(context))
                .containsExactly(KeyValue.of("gen_ai.operation.name", "execute_tool"));
    }

    @Test
    void should_not_record_arguments_or_result_by_default() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", null);
        context.setToolResult("sunny");

        assertThat(keys(convention.getHighCardinalityKeyValues(context)))
                .doesNotContain("gen_ai.tool.call.arguments", "gen_ai.tool.call.result");
    }

    @Test
    void should_record_arguments_and_result_when_asked() {
        DefaultToolExecutionConvention withBoth = new DefaultToolExecutionConvention(true, true);
        ToolExecutionObservationContext context = context("call_1", "getWeather", null);
        context.setToolResult("sunny");

        assertThat(withBoth.getHighCardinalityKeyValues(context))
                .contains(
                        KeyValue.of("gen_ai.tool.call.arguments", "{}"),
                        KeyValue.of("gen_ai.tool.call.result", "sunny"));
        // the timer tags stay the same
        assertThat(keys(withBoth.getLowCardinalityKeyValues(context)))
                .isEqualTo(keys(convention.getLowCardinalityKeyValues(context)));
    }

    @Test
    void should_record_only_what_was_asked() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", null);
        context.setToolResult("sunny");

        assertThat(keys(new DefaultToolExecutionConvention(true, false).getHighCardinalityKeyValues(context)))
                .contains("gen_ai.tool.call.arguments")
                .doesNotContain("gen_ai.tool.call.result");
        assertThat(keys(new DefaultToolExecutionConvention(false, true).getHighCardinalityKeyValues(context)))
                .contains("gen_ai.tool.call.result")
                .doesNotContain("gen_ai.tool.call.arguments");
    }

    @Test
    void should_skip_a_result_that_is_not_there_yet() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", null);

        assertThat(keys(new DefaultToolExecutionConvention(true, true).getHighCardinalityKeyValues(context)))
                .doesNotContain("gen_ai.tool.call.result");
    }

    private static ToolExecutionObservationContext context(String id, String name, String description) {
        ToolExecutionRequest request =
                ToolExecutionRequest.builder().id(id).name(name).arguments("{}").build();
        return new ToolExecutionObservationContext(request, description);
    }

    private static java.util.List<String> keys(KeyValues keyValues) {
        return keyValues.stream().map(KeyValue::getKey).sorted().toList();
    }
}
