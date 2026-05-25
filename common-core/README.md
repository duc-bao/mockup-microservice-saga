# common-core

Shared contracts for consistent API response and Kafka event envelopes with trace metadata.

## Key classes
- `ApiResponse<T>`: standard REST response envelope
- `KafkaPayload<T>`: business event payload with trace + domain metadata
- `KafkaMessage<T>`: message wrapper (topic/key/headers/payload)
- `TraceInfo`: trace + business flow context (`correlationId`, `sagaId`, `workflow`, `step`)
- `TraceInfoFactory`: helper to create trace info from OTel context and map to Kafka headers

## Suggested usage
1. Build `TraceInfo` in controller/service before publishing event.
2. Put `TraceInfo` into `KafkaPayload` and also copy to Kafka headers.
3. Consumer reads headers + payload trace fields for business trace continuity.
