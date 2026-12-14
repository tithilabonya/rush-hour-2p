package com.university.rushhour.io;

import com.university.rushhour.model.Board;
import java.io.InputStream;

/**
 * Strategy Pattern interface for loading Rush Hour board configurations from external sources.
 */
public interface BoardParser {

    /**
     * Parses a stream into a validated Board domain object.
     *
     * @param inputStream source stream containing board configuration data
     * @return constructed Board
     * @throws Exception if parsing or board validation fails
     */
    Board parse(InputStream inputStream) throws Exception;
}
