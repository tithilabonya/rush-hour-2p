package com.university.rushhour.persistence;

import com.university.rushhour.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * H2 In-Memory JDBC implementation of BoardRepository.
 * Initializes schema from createDbScript.txt and supports saving by name and loading by ID.
 */
public class H2BoardRepository implements BoardRepository {
    private static final Logger logger = LoggerFactory.getLogger(H2BoardRepository.class);
    private final String jdbcUrl;

    /**
     * Connects to the H2 database and executes createDbScript.txt.
     *
     * @param jdbcUrl H2 JDBC URL (e.g., "jdbc:h2:mem:rushhour;DB_CLOSE_DELAY=-1")
     * @throws Exception if script loading or SQL execution fails
     */
    public H2BoardRepository(String jdbcUrl) throws Exception {
        this.jdbcUrl = jdbcUrl;
        runInitScript("createDbScript.txt");
    }

    private void runInitScript(String resourceName) throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IllegalStateException("Missing database script: " + resourceName);
            }
            String sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));

            try (Connection conn = DriverManager.getConnection(jdbcUrl);
                 Statement stmt = conn.createStatement()) {
                for (String statement : sql.split(";")) {
                    if (!statement.isBlank()) {
                        stmt.execute(statement.trim());
                    }
                }
                logger.info("Initialized H2 In-Memory Database using {}", resourceName);
            }
        }
    }

    @Override
    public int saveBoard(String name, Board board) throws SQLException {
        try (Connection conn = DriverManager.getConnection(jdbcUrl)) {
            conn.setAutoCommit(false);
            try {
                int boardId;
                try (PreparedStatement insBoard = conn.prepareStatement(
                        "INSERT INTO boards(name, rows, cols) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    insBoard.setString(1, name);
                    insBoard.setInt(2, board.getRows());
                    insBoard.setInt(3, board.getCols());
                    insBoard.executeUpdate();
                    try (ResultSet keys = insBoard.getGeneratedKeys()) {
                        keys.next();
                        boardId = keys.getInt(1);
                    }
                }

                try (PreparedStatement insExit = conn.prepareStatement(
                        "INSERT INTO board_exits(board_id, owner, row_idx, col_idx, side) VALUES (?, ?, ?, ?, ?)")) {
                    for (Exit exit : board.getExits().values()) {
                        insExit.setInt(1, boardId);
                        insExit.setString(2, exit.owner().name());
                        insExit.setInt(3, exit.position().row());
                        insExit.setInt(4, exit.position().col());
                        insExit.setString(5, exit.side());
                        insExit.addBatch();
                    }
                    insExit.executeBatch();
                }

                try (PreparedStatement insVeh = conn.prepareStatement(
                        "INSERT INTO board_vehicles(board_id, vehicle_id, type, orientation, length, head_row, head_col) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    for (Vehicle v : board.getVehicles()) {
                        insVeh.setInt(1, boardId);
                        insVeh.setString(2, v.getId());
                        insVeh.setString(3, v.getType().name());
                        insVeh.setString(4, v.getOrientation().name());
                        insVeh.setInt(5, v.getLength());
                        insVeh.setInt(6, v.getHeadPosition().row());
                        insVeh.setInt(7, v.getHeadPosition().col());
                        insVeh.addBatch();
                    }
                    insVeh.executeBatch();
                }

                conn.commit();
                logger.info("Saved board '{}' to H2 database with ID={}", name, boardId);
                return boardId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public Optional<Board> loadBoardById(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement psBoard = conn.prepareStatement("SELECT rows, cols FROM boards WHERE id = ?")) {
            psBoard.setInt(1, id);
            try (ResultSet rs = psBoard.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Board.Builder builder = new Board.Builder(rs.getInt("rows"), rs.getInt("cols"));

                try (PreparedStatement psExits = conn.prepareStatement(
                        "SELECT owner, row_idx, col_idx, side FROM board_exits WHERE board_id = ?")) {
                    psExits.setInt(1, id);
                    try (ResultSet rsExits = psExits.executeQuery()) {
                        while (rsExits.next()) {
                            builder.withExit(new Exit(
                                    Player.valueOf(rsExits.getString("owner")),
                                    new Position(rsExits.getInt("row_idx"), rsExits.getInt("col_idx")),
                                    rsExits.getString("side")
                            ));
                        }
                    }
                }

                try (PreparedStatement psVeh = conn.prepareStatement(
                        "SELECT vehicle_id, type, orientation, length, head_row, head_col FROM board_vehicles WHERE board_id = ?")) {
                    psVeh.setInt(1, id);
                    try (ResultSet rsVeh = psVeh.executeQuery()) {
                        while (rsVeh.next()) {
                            builder.withVehicle(new Vehicle(
                                    rsVeh.getString("vehicle_id"),
                                    VehicleType.valueOf(rsVeh.getString("type")),
                                    Orientation.valueOf(rsVeh.getString("orientation")),
                                    rsVeh.getInt("length"),
                                    new Position(rsVeh.getInt("head_row"), rsVeh.getInt("head_col"))
                            ));
                        }
                    }
                }

                logger.info("Loaded board ID={} from H2 database.", id);
                return Optional.of(builder.build());
            }
        }
    }

    @Override
    public Map<Integer, String> listBoards() throws SQLException {
        Map<Integer, String> result = new LinkedHashMap<>();
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name FROM boards ORDER BY id")) {
            while (rs.next()) {
                result.put(rs.getInt("id"), rs.getString("name"));
            }
        }
        return result;
    }
}
