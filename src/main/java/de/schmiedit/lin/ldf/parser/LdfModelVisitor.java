package de.schmiedit.lin.ldf.parser;

import de.schmiedit.lin.ldf.*;
import de.schmiedit.lin.ldf.model.*;
import de.schmiedit.lin.ldf.parser.LINDescriptionFileBaseVisitor;
import de.schmiedit.lin.ldf.parser.LINDescriptionFileParser;
import de.schmiedit.lin.ldf.model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LdfModelVisitor extends LINDescriptionFileBaseVisitor<Object> {

    @Override
    public LdfDocument visitLin_description_file(LINDescriptionFileParser.Lin_description_fileContext ctx) {

        Header header = null;
        Nodes nodes = null;
        List<Signal> signals = new ArrayList<>();
        List<Frame> frames = new ArrayList<>();
        List<SignalEncoding> encodings = new ArrayList<>();
        List<SignalRepresentation> representations = new ArrayList<>();
        List<ScheduleTable> scheduleTables = new ArrayList<>();

        if (ctx.header() != null) {
            header = (Header) visit(ctx.header());
        }

        for (LINDescriptionFileParser.SectionContext sec : ctx.section()) {
            if (sec.nodesSection() != null) {
                nodes = (Nodes) visit(sec.nodesSection());
            } else if (sec.signalsSection() != null) {
                signals.addAll((List<Signal>) visit(sec.signalsSection()));
            } else if (sec.framesSection() != null) {
                frames.addAll((List<Frame>) visit(sec.framesSection()));
            } else if (sec.encodingSection() != null) {
                encodings.addAll((List<SignalEncoding>) visit(sec.encodingSection()));
            } else if (sec.representationSection() != null) {
                representations.addAll((List<SignalRepresentation>) visit(sec.representationSection()));
            } else if (sec.scheduleSection() != null) {
                scheduleTables.addAll((List<ScheduleTable>) visit(sec.scheduleSection()));
            }
        }

        return new LdfDocument(header, nodes, signals, frames, encodings, representations, scheduleTables);
    }

    @Override
    public Nodes visitNodesSection(LINDescriptionFileParser.NodesSectionContext ctx) {
        String master = ctx.masterName.getText();
        double timeBase = Double.parseDouble(ctx.timeBase.getText());
        double jitter = Double.parseDouble(ctx.jitter.getText());

        List<String> slaves = ctx.slaveName.stream()
                .map(org.antlr.v4.runtime.Token::getText)
                .toList();

        return new Nodes(master, timeBase, jitter, slaves);
    }

    @Override
    public Object visitHeader(LINDescriptionFileParser.HeaderContext ctx) {
        String protocolVersion = null;
        String languageVersion = null;
        double speed = 0.0;

        for (LINDescriptionFileParser.HeaderItemContext item : ctx.headerItem()) {
            if (item.STRING() != null) {
                String text = item.STRING().getText().replace("\"", "");
                if (item.getChild(0).getText().equals("LIN_protocol_version")) {
                    protocolVersion = text;
                } else if (item.getChild(0).getText().equals("LIN_language_version")) {
                    languageVersion = text;
                }
            } else if (item.getChild(0).getText().equals("LIN_speed")) {
                String speedStr = item.FLOAT() != null ? item.FLOAT().getText() : item.INT().getText();
                speed = Double.parseDouble(speedStr);
            }
        }

        return new Header(protocolVersion, languageVersion, speed);
    }

    @Override
    public List<Signal> visitSignalsSection(LINDescriptionFileParser.SignalsSectionContext ctx) {
        List<Signal> signals = new ArrayList<>();
        for (LINDescriptionFileParser.SignalDefContext sigCtx : ctx.signalDef()) {
            String name = sigCtx.name.getText();
            int size = Integer.parseInt(sigCtx.size.getText());
            String initValStr = sigCtx.init.getText();
            List<Integer> initVal = Arrays.stream(initValStr
                            .replace("{", "")
                            .replace("}", "")
                            .split(",\\s*"))
                    .map(this::parseInteger)
                    .toList();
            String publisher = sigCtx.publisher.getText();
            List<String> subscribers = sigCtx.subscriber.stream().map(t -> t.getText()).toList();

            signals.add(new Signal(name, size, initVal, publisher, subscribers));
        }
        return signals;
    }

    @Override
    public List<Frame> visitFramesSection(LINDescriptionFileParser.FramesSectionContext ctx) {
        List<Frame> frames = new ArrayList<>();
        for (LINDescriptionFileParser.FrameDefContext frameCtx : ctx.frameDef()) {
            String name = frameCtx.name.getText();
            int id = parseInteger(frameCtx.id.getText());
            String publisher = frameCtx.publisher.getText();
            int length = Integer.parseInt(frameCtx.length.getText());

            List<FrameSignalMapping> frameSignals = new ArrayList<>();
            for (LINDescriptionFileParser.FrameSignalContext fsCtx : frameCtx.frameSignal()) {
                frameSignals.add(new FrameSignalMapping(
                        fsCtx.signalName.getText(),
                        Integer.parseInt(fsCtx.startBit.getText())
                ));
            }

            frames.add(new Frame(name, id, publisher, length, frameSignals));
        }
        return frames;
    }

    @Override
    public List<SignalEncoding> visitEncodingSection(LINDescriptionFileParser.EncodingSectionContext ctx) {
        List<SignalEncoding> encodings = new ArrayList<>();

        for (LINDescriptionFileParser.EncodingDefContext encDefCtx : ctx.encodingDef()) {
            String encodingName = encDefCtx.name.getText();
            List<EncodingType> types = new ArrayList<>();

            for (LINDescriptionFileParser.EncodingTypeContext typeCtx : encDefCtx.encodingType()) {
                String typeName = typeCtx.getChild(0).getText();

                if ("physical_value".equals(typeName)) {
                    double min = Double.parseDouble(typeCtx.min.getText());
                    double max = Double.parseDouble(typeCtx.max.getText());
                    double factor = Double.parseDouble(typeCtx.factor.getText());
                    double offset = Double.parseDouble(typeCtx.offset.getText());
                    String unit = typeCtx.unit != null ? typeCtx.unit.getText().replace("\"", "") : null;

                    types.add(new EncodingType("physical_value", min, max, factor, offset, unit));

                } else if ("logical_value".equals(typeName)) {
                    double val = parseInteger(typeCtx.val.getText());
                    String text = typeCtx.text != null ? typeCtx.text.getText().replace("\"", "") : null;

                    types.add(new EncodingType("logical_value", val, val, 1.0, 0.0, text));
                }
            }

            encodings.add(new SignalEncoding(encodingName, types));
        }
        return encodings;
    }

    @Override
    public List<SignalRepresentation> visitRepresentationSection(LINDescriptionFileParser.RepresentationSectionContext ctx) {
        List<SignalRepresentation> representations = new ArrayList<>();

        for (LINDescriptionFileParser.RepresentationDefContext repDefCtx : ctx.representationDef()) {
            String encodingName = repDefCtx.encodingName.getText();
            List<String> signalNames = repDefCtx.signalName.stream()
                    .map(token -> token.getText())
                    .toList();

            representations.add(new SignalRepresentation(encodingName, signalNames));
        }
        return representations;
    }

    @Override
    public List<ScheduleTable> visitScheduleSection(LINDescriptionFileParser.ScheduleSectionContext ctx) {
        List<ScheduleTable> tables = new ArrayList<>();

        for (LINDescriptionFileParser.ScheduleDefContext schedDefCtx : ctx.scheduleDef()) {
            String tableName = schedDefCtx.name.getText();
            List<ScheduleEntry> entries = new ArrayList<>();

            for (LINDescriptionFileParser.ScheduleEntryContext entryCtx : schedDefCtx.scheduleEntry()) {
                String frameName = entryCtx.frameName.getText();
                double delayMs = Double.parseDouble(entryCtx.delay.getText());

                entries.add(new ScheduleEntry(frameName, delayMs));
            }

            tables.add(new ScheduleTable(tableName, entries));
        }
        return tables;
    }

    private int parseInteger(String text) {
        if (text.startsWith("0x") || text.startsWith("0X")) {
            return Integer.parseInt(text.substring(2), 16);
        }
        return Integer.parseInt(text);
    }
}