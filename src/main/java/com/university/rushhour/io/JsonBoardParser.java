package com.university.rushhour.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.rushhour.model.*;

import java.io.InputStream;

/**
 * Parses JSON (.json) level configuration files into Board instances.
 */
public class JsonBoardParser implements BoardParser {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Board parse(InputStream inputStream) throws Exception {
        JsonNode root = mapper.readTree(inputStream);
        int rows = root.get("rows").asInt();
        int cols = root.get("cols").asInt();

        Board.Builder builder = new Board.Builder(rows, cols);

        for (JsonNode exitNode : root.get("exits")) {
            Player owner = Player.valueOf(exitNode.get("owner").asText().toUpperCase());
            Position pos = Position.fromAlgebraic(exitNode.get("position").asText());
            String side = exitNode.get("side").asText().toUpperCase();
            builder.withExit(new Exit(owner, pos, side));
        }

        for (JsonNode vNode : root.get("vehicles")) {
            String id = vNode.get("id").asText();
            VehicleType type = VehicleType.valueOf(vNode.get("type").asText().toUpperCase());
            Orientation orientation = Orientation.valueOf(vNode.get("orientation").asText().toUpperCase());
            int length = vNode.get("length").asInt();
            Position head = Position.fromAlgebraic(vNode.get("head").asText());
            builder.withVehicle(new Vehicle(id, type, orientation, length, head));
        }

        return builder.build();
    }
}
