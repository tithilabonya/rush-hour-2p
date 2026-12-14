package com.university.rushhour.io;

/**
 * Factory selecting the appropriate BoardParser strategy based on file extension (.txt, .xml, .json).
 */
public class BoardParserFactory {

    /**
     * Returns a parser matching the file extension.
     *
     * @param filePath path to the external board file
     * @return matching BoardParser implementation
     */
    public static BoardParser getParser(String filePath) {
        String lower = filePath.toLowerCase();
        if (lower.endsWith(".json")) return new JsonBoardParser();
        if (lower.endsWith(".xml")) return new XmlBoardParser();
        if (lower.endsWith(".txt")) return new TextBoardParser();
        throw new IllegalArgumentException("Unsupported board file extension: " + filePath);
    }
}
