package de.schmiedit.lin.ldf;

import de.schmiedit.lin.ldf.model.LdfDocument;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LdfWriterTest {

    @Test
    void writeAndReParse() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("power_window_test.ldf")) {
            assertNotNull(inputStream, "LDF not found");
            LdfDocument loadedLdf = LdfParser.parse(inputStream);

            StringWriter sw = new StringWriter();
            LdfWriter.write(loadedLdf, sw);

            String ldfWritten = sw.toString();
            LdfDocument ldf = LdfParser.parse(ldfWritten);

            // Basic Assertions
            assertNotNull(ldf);
            assertEquals("2.1", ldf.header().protocolVersion());
            assertEquals(19.2, ldf.header().speedKbps(), 0.001);

            // Nodes
            assertEquals("DoorECU", ldf.nodes().master());
            assertTrue(ldf.nodes().slaves().contains("PowerWindowSlave"));

            // Signals
            assertEquals(7, ldf.signals().size());
            assertTrue(ldf.signals().stream().anyMatch(s -> s.name().equals("Win_ControlCmd")));
            assertTrue(ldf.signals().stream().anyMatch(s -> s.name().equals("Win_EndSwitchState")));
            assertTrue(ldf.signals().stream().anyMatch(s -> s.name().equals("Win_DiagnosticData")));

            assertTrue(ldf.signals().stream().anyMatch(s -> s.name().equals("Win_DiagnosticData")));
            var diagSignal = ldf.signals().stream().filter(s -> s.name().equals("Win_DiagnosticData"))
                    .findAny()
                    .get();
            assertEquals(3, diagSignal.initValue().size());

            // Frames
            assertEquals(3, ldf.frames().size());
            assertTrue(ldf.frames().stream().anyMatch(f -> f.id() == 16 && f.name().equals("Win_ControlFrame")));
            assertTrue(ldf.frames().stream().anyMatch(f -> f.id() == 17 && f.name().equals("Win_StatusFrame")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
