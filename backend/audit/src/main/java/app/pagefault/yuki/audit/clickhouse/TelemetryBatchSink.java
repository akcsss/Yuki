package app.pagefault.yuki.audit.clickhouse;

import app.pagefault.yuki.domain.telemetry.AuditLogRecord;
import app.pagefault.yuki.domain.telemetry.LlmSpanRecord;
import app.pagefault.yuki.domain.telemetry.ToolCallLogRecord;

import java.util.List;

/**
 * Batch sink abstraction implemented by {@link ClickHouseTelemetryWriter} for high-throughput
 * micro-batched OLAP persistence.
 */
public interface TelemetryBatchSink {

    void writeLlmSpans(List<LlmSpanRecord> spans);

    void writeToolCalls(List<ToolCallLogRecord> records);

    void writeAuditLogs(List<AuditLogRecord> records);
}
