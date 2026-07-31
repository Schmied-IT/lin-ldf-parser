package de.schmiedit.lin.ldf.model;

import java.util.List;

public record Nodes(String master, double timeBase, double jitter, List<String> slaves) {}
