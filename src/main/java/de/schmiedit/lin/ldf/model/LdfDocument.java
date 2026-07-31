package de.schmiedit.lin.ldf.model;

import java.util.List;

public record LdfDocument(
        Header header,
        Nodes nodes,
        List<Signal> signals,
        List<Frame> frames,
        List<SignalEncoding> encodings,
        List<SignalRepresentation> representations,
        List<ScheduleTable> scheduleTables
) {}

