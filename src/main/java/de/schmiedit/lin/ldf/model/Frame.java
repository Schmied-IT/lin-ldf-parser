package de.schmiedit.lin.ldf.model;

import java.util.List;

public record Frame(String name, int id, String publisher, int lengthBytes, List<FrameSignalMapping> signals) {}
