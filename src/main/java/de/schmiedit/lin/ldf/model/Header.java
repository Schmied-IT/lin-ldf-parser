package de.schmiedit.lin.ldf.model;

public record Header(
        String protocolVersion,
        String languageVersion,
        double speedKbps
) {
}
