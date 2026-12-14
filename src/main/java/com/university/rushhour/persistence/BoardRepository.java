package com.university.rushhour.persistence;

import com.university.rushhour.model.Board;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

/**
 * Repository interface for saving and retrieving boards in a relational database.
 */
public interface BoardRepository {
    int saveBoard(String name, Board board) throws SQLException;
    Optional<Board> loadBoardById(int id) throws SQLException;
    Map<Integer, String> listBoards() throws SQLException;
}
