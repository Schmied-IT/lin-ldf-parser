package de.schmiedit.lin.ldf;


import de.schmiedit.lin.ldf.model.LdfDocument;
import de.schmiedit.lin.ldf.parser.LINDescriptionFileLexer;
import de.schmiedit.lin.ldf.parser.LINDescriptionFileParser;
import de.schmiedit.lin.ldf.parser.LdfModelVisitor;
import org.antlr.v4.runtime.*;

import java.io.IOException;
import java.io.InputStream;

public class LdfParser {

    public static LdfDocument parse(InputStream inputStream) throws IOException {
        CharStream stream = CharStreams.fromStream(inputStream);
        return parseCharStream(stream);
    }

    public static LdfDocument parse(String ldfContent) {
        CharStream stream = CharStreams.fromString(ldfContent);
        return parseCharStream(stream);
    }

    private static LdfDocument parseCharStream(CharStream stream) {
        LINDescriptionFileLexer lexer = new LINDescriptionFileLexer(stream);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        LINDescriptionFileParser parser = new LINDescriptionFileParser(tokens);

        // Wirf Exceptions bei Syntax-Fehlern
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int charPositionInLine, String msg, RecognitionException e) {
                throw new LdfParseException(line + ":" + charPositionInLine + " - " + msg, e);
            }
        });

        LINDescriptionFileParser.Lin_description_fileContext tree = parser.lin_description_file();
        LdfModelVisitor visitor = new LdfModelVisitor();
        return (LdfDocument) visitor.visit(tree);
    }
}