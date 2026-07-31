package de.schmiedit.lin.ldf;

import de.schmiedit.lin.ldf.model.*;
import de.schmiedit.lin.ldf.model.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public class LdfWriter {

    public static void write(LdfDocument ldf, OutputStream outputStream) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            write(ldf, writer);
        }
    }

    public static void write(LdfDocument ldf, Writer w) throws IOException {
        // Header
        w.write("LIN_description_file;\n");
        w.write(String.format("LIN_protocol_version = \"%s\";\n", ldf.header().protocolVersion()));
        w.write(String.format("LIN_language_version = \"%s\";\n", ldf.header().languageVersion()));
        w.write(String.format(Locale.US, "LIN_speed = %.1f kbps;\n\n", ldf.header().speedKbps()));

        // Nodes
        if (ldf.nodes() != null) {
            w.write("Nodes {\n");
            w.write(String.format(Locale.US, "  Master: %s, %.2f ms, %.2f ms ;\n",
                    ldf.nodes().master(), ldf.nodes().timeBase(), ldf.nodes().jitter()));
            w.write(String.format("  Slaves: %s ;\n", String.join(", ", ldf.nodes().slaves())));
            w.write("}\n\n");
        }

        // Signals
        if (ldf.signals() != null && !ldf.signals().isEmpty()) {
            w.write("Signals {\n");
            for (Signal sig : ldf.signals()) {
                var initValue = sig.initValue().stream().map(Objects::toString).collect(Collectors.joining(", "));
                if(sig.initValue().size() > 1){
                    initValue = "{"+initValue+"}";
                }
                w.write(String.format("  %s: %d, %s, %s, %s ;\n",
                        sig.name(), sig.sizeBits(), initValue,
                        sig.publisher(), String.join(", ", sig.subscribers())));
            }
            w.write("}\n\n");
        }

        // Frames
        if (ldf.frames() != null && !ldf.frames().isEmpty()) {
            w.write("Frames {\n");
            for (Frame frame : ldf.frames()) {
                w.write(String.format("  %s: %d, %s, %d {\n",
                        frame.name(), frame.id(), frame.publisher(), frame.lengthBytes()));
                for (FrameSignalMapping mapping : frame.signals()) {
                    w.write(String.format("    %s, %d ;\n", mapping.signalName(), mapping.startBit()));
                }
                w.write("  }\n");
            }
            w.write("}\n\n");
        }

        // Signal Encoding Types
        if (ldf.encodings() != null && !ldf.encodings().isEmpty()) {
            w.write("Signal_encoding_types {\n");
            for (SignalEncoding enc : ldf.encodings()) {
                w.write(String.format("  %s {\n", enc.name()));
                for (EncodingType type : enc.types()) {
                    if ("physical_value".equals(type.type())) {
                        if (type.unit() != null && !type.unit().isBlank()) {
                            w.write(String.format(Locale.US, "    physical_value, %s, %s, %s, %s, \"%s\" ;\n",
                                    formatNumber(type.min()), formatNumber(type.max()),
                                    formatNumber(type.factor()), formatNumber(type.offset()), type.unit()));
                        } else {
                            w.write(String.format(Locale.US, "    physical_value, %s, %s, %s, %s ;\n",
                                    formatNumber(type.min()), formatNumber(type.max()),
                                    formatNumber(type.factor()), formatNumber(type.offset())));
                        }
                    } else if ("logical_value".equals(type.type())) {
                        if (type.unit() != null && !type.unit().isBlank()) {
                            w.write(String.format(Locale.US, "    logical_value, %d, \"%s\" ;\n",
                                    (int) type.min(), type.unit()));
                        } else {
                            w.write(String.format(Locale.US, "    logical_value, %d ;\n", (int) type.min()));
                        }
                    }
                }
                w.write("  }\n");
            }
            w.write("}\n\n");
        }

        // Signal Representation
        if (ldf.representations() != null && !ldf.representations().isEmpty()) {
            w.write("Signal_representation {\n");
            for (SignalRepresentation rep : ldf.representations()) {
                w.write(String.format("  %s : %s ;\n",
                        rep.encodingName(), String.join(", ", rep.signalNames())));
            }
            w.write("}\n\n");
        }

        // Schedule Tables
        if (ldf.scheduleTables() != null && !ldf.scheduleTables().isEmpty()) {
            w.write("Schedule_tables {\n");
            for (ScheduleTable table : ldf.scheduleTables()) {
                w.write(String.format("  %s {\n", table.name()));
                for (ScheduleEntry entry : table.entries()) {
                    w.write(String.format(Locale.US, "    %s delay %.2f ms ;\n",
                            entry.frameName(), entry.delayMs()));
                }
                w.write("  }\n");
            }
            w.write("}\n");
        }
    }

    private static String formatNumber(double number) {
        if (number == (long) number) {
            return String.format("%d", (long) number);
        } else {
            return String.format(Locale.US, "%s", number);
        }
    }
}