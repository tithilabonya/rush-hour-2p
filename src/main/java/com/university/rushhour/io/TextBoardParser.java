package com.university.rushhour.io;

import com.university.rushhour.model.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Parses plain-text (.txt) board level definitions.
 */
public class TextBoardParser implements BoardParser {

    @Override
    public Board parse(InputStream inputStream) throws Exception {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) throw new IllegalArgumentException("Empty board text file.");
            String[] dims = header.trim().split("\\s+");
            Board.Builder builder = new Board.Builder(Integer.parseInt(dims[0]), Integer.parseInt(dims[1]));

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] tokens = line.split("\\s+");
                if (tokens[0].equalsIgnoreCase("EXIT")) {
                    builder.withExit(new Exit(
                            Player.valueOf(tokens[1].toUpperCase()),
                            Position.fromAlgebraic(tokens[2]),
                            tokens[3].toUpperCase()
                    ));
                } else if (tokens[0].equalsIgnoreCase("VEHICLE")) {
                    builder.withVehicle(new Vehicle(
                            tokens[1],
                            VehicleType.valueOf(tokens[2].toUpperCase()),
                            Orientation.valueOf(tokens[3].toUpperCase()),
                            Integer.parseInt(tokens[4]),
                            Position.fromAlgebraic(tokens[5])
                    ));
                }
            }
            return builder.build();
        }
    }
}
