package com.university.rushhour.persistence;

import com.university.rushhour.Main;
import com.university.rushhour.model.Board;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies H2 in-memory database initialization via createDbScript.txt and SAVE/LOAD by ID.
 */
class H2BoardRepositoryTest {

    @Test
    void testSaveByNameAndLoadById() throws Exception {
        String dbUrl = "jdbc:h2:mem:test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        H2BoardRepository repo = new H2BoardRepository(dbUrl);

        Board original = Main.createDefaultBoard();
        int generatedId = repo.saveBoard("custom_arena", original);

        assertEquals("custom_arena", repo.listBoards().get(generatedId));

        Optional<Board> loaded = repo.loadBoardById(generatedId);
        assertTrue(loaded.isPresent());
        assertEquals(original.getRows(), loaded.get().getRows());
        assertEquals(original.getCols(), loaded.get().getCols());
        assertEquals(original.getVehicles().size(), loaded.get().getVehicles().size());
    }
}
