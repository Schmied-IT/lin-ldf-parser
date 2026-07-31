package de.schmiedit.lin.ldf.model;

import java.util.List;

public record Signal(String name, int sizeBits, List<Integer> initValue, String publisher, List<String> subscribers) {}
