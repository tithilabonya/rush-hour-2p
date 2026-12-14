package com.university.rushhour.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.university.rushhour.model.*;
import java.io.InputStream;

/**
 * Parses XML (.xml) board level definitions using Jackson XmlMapper.
 */
public class XmlBoardParser implements BoardParser {
    private final XmlMapper xmlMapper = new XmlMapper();

    @Override
    public Board parse(InputStream inputStream) throws Exception {
        JsonNode root = xmlMapper.readTree(inputStream);
        int rows = root.get("rows").asInt();
        int cols = root.get("cols").asInt();
        Board.Builder builder = new Board.Builder(rows, cols);

        JsonNode exitsNode = root.get("exits").get("exit");
        if (exitsNode.isArray()) {
            for (JsonNode e : exitsNode) addExit(builder, e);
        } else {
            addExit(builder, exitsNode);
        }

        JsonNode vehNode = root.get("vehicles").get("vehicle");
        if (vehNode.isArray()) {
            for (JsonNode v : vehNode) addVehicle(builder, v);
        } else {
            addVehicle(builder, vehNode);
        }
        return builder.build();
    }

    private void addExit(Board.Builder builder, JsonNode e) {
        builder.withExit(new Exit(
                Player.valueOf(e.get("owner").asText().toUpperCase()),
                Position.fromAlgebraic(e.get("position").asText()),
                e.get("side").asText().toUpperCase()
        ));
    }

    private void addVehicle(Board.Builder builder, JsonNode v) {
        builder.withVehicle(new Vehicle(
                v.get("id").asText(),
                VehicleType.valueOf(v.get("type").asText().toUpperCase()),
                Orientation.valueOf(v.get("orientation").asText().toUpperCase()),
                v.get("length").asInt(),
                Position.fromAlgebraic(v.get("head").asText())
        ));
    }
}
