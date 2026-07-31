package de.schmiedit.lin.ldf;

import de.schmiedit.lin.ldf.model.LdfDocument;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class LdfParserTest {

    @Test
    void parse() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("power_window_test.ldf")) {
            assertNotNull(inputStream, "LDF not found");
            LdfDocument ldf = LdfParser.parse(inputStream);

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

    @Test
    void testCompleteLdfParsing() throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("power_window_test.ldf")) {
            assertNotNull(inputStream, "LDF not found");
            LdfDocument ldf = LdfParser.parse(inputStream);

            // Encodings
            assertEquals(4, ldf.encodings().size());

            // Logical Value
            var controlCmdEnc = ldf.encodings().stream()
                    .filter(e -> e.name().equals("Enc_ControlCmd"))
                    .findFirst()
                    .orElseThrow();
            assertEquals(4, controlCmdEnc.types().size());
            assertTrue(controlCmdEnc.types().stream().anyMatch(t -> "MOVE_UP".equals(t.unit()))); // Text Mapped in Unit

            // Physical Value
            var currentEnc = ldf.encodings().stream()
                    .filter(e -> e.name().equals("Enc_MotorCurrent"))
                    .findFirst()
                    .orElseThrow();
            var physType = currentEnc.types().get(0);
            assertEquals("physical_value", physType.type());
            assertEquals(0.0, physType.min());
            assertEquals(1023.0, physType.max());
            assertEquals(0.05, physType.factor(), 0.0001);
            assertEquals("A", physType.unit());

            // Signal Representation
            assertEquals(4, ldf.representations().size());
            var posRep = ldf.representations().stream()
                    .filter(r -> r.encodingName().equals("Enc_Position"))
                    .findFirst()
                    .orElseThrow();
            assertEquals(2, posRep.signalNames().size());
            assertTrue(posRep.signalNames().contains("Win_TargetPosition"));
            assertTrue(posRep.signalNames().contains("Win_CurrentPosition"));

            // Sched Tables
            assertEquals(2, ldf.scheduleTables().size());
            var normalSchedule = ldf.scheduleTables().stream()
                    .filter(s -> s.name().equals("NormalOperationSchedule"))
                    .findFirst()
                    .orElseThrow();
            assertEquals(2, normalSchedule.entries().size());
            assertEquals("Win_ControlFrame", normalSchedule.entries().get(0).frameName());
            assertEquals(10.0, normalSchedule.entries().get(0).delayMs(), 0.001);
        }
    }

    @Test
    void testParseErrorOnInvalidSyntax() {
        String invalidLdf = """
                LIN_description_file
                LIN_protocol_version = "2.1";
                """;

        assertThrows(LdfParseException.class, () -> {
            LdfParser.parse(invalidLdf);
        });
    }
}