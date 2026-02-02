package com.ttta.core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import com.ttta.entity.Category;
import com.ttta.entity.PlayerData;
import com.ttta.entity.MatchDetails;
import com.ttta.security.Role;
import com.ttta.utils.PasswordHasher;

/**
 * PostgreSQL gateway with schema setup and game-specific queries.
 */
public class DataBase {

    private static final String HOST = envOrDefault("TTTA_DB_HOST", "localhost");
    private static final String PORT = envOrDefault("TTTA_DB_PORT", "1764");
    private static final String DB_NAME = envOrDefault("TTTA_DB_NAME", "ttta");
    private static final String USER = envOrDefault("TTTA_DB_USER", "postgres");
    private static final String PASSWORD = envOrDefault("TTTA_DB_PASSWORD", "wsp042");

    private static final String CREATE_TABLES = """
            CREATE TABLE IF NOT EXISTS player (
                id SERIAL PRIMARY KEY,
                login VARCHAR(16) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                elo INTEGER DEFAULT 1000,
                wins INTEGER DEFAULT 0,
                losses INTEGER DEFAULT 0,
                matches INTEGER DEFAULT 0,
                role VARCHAR(16) DEFAULT 'PLAYER'
            );

            CREATE TABLE IF NOT EXISTS category (
                id SERIAL PRIMARY KEY,
                name VARCHAR(32) UNIQUE NOT NULL
            );

            CREATE TABLE IF NOT EXISTS match (
                id SERIAL PRIMARY KEY,
                player1 INTEGER NOT NULL,
                player2 INTEGER NOT NULL,
                winner INTEGER,
                moves INTEGER NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                category_id INTEGER,
                FOREIGN KEY (player1) REFERENCES player(id) ON DELETE CASCADE,
                FOREIGN KEY (player2) REFERENCES player(id) ON DELETE CASCADE,
                FOREIGN KEY (winner) REFERENCES player(id) ON DELETE SET NULL
            );

            CREATE INDEX IF NOT EXISTS idx_match_player1 ON match(player1);
            CREATE INDEX IF NOT EXISTS idx_match_player2 ON match(player2);
            CREATE INDEX IF NOT EXISTS idx_match_winner ON match(winner);
            CREATE INDEX IF NOT EXISTS idx_match_category ON match(category_id);
            """;
    private static final String REGISTER_PLAYER = "INSERT INTO player (login, password) VALUES (?, ?)";
    private static final String LOGIN_PLAYER = "SELECT id, password FROM player WHERE login = ?";
    private static final String UPDATE_PLAYER_ROLE = "UPDATE player SET role = ? WHERE login = ?";
    private static final String ADD_MATCH =
        "INSERT INTO match (player1, player2, winner, moves) VALUES (?, ?, ?, ?) RETURNING id";
    private static final String ADD_MATCH_WITH_CATEGORY =
        "INSERT INTO match (player1, player2, winner, moves, category_id) VALUES (?, ?, ?, ?, ?) RETURNING id";
    private static final String UPDATE_PLAYER_MATCHES = "UPDATE player SET matches = matches + 1 WHERE id = ?";
    private static final String UPDATE_PLAYER_WINS = "UPDATE player SET wins = wins + 1 WHERE id = ?";
    private static final String UPDATE_PLAYER_LOSSES = "UPDATE player SET losses = losses + 1 WHERE id = ?";
    private static final String UPDATE_PLAYER_ELO = "UPDATE player SET elo = ? WHERE id = ?";
    private static final String GET_PLAYER_STATS =
        "SELECT login, elo, wins, losses, matches, role FROM player WHERE id = ?";
    private static final String GET_ALL_PLAYERS =
        "SELECT id, login, elo, wins, losses, matches, role FROM player ORDER BY id ASC";
    private static final String GET_LEADERBOARD = "SELECT login, elo FROM player ORDER BY elo DESC";
    private static final String ADD_CATEGORY = "INSERT INTO category (name) VALUES (?) RETURNING id";
    private static final String GET_CATEGORIES = "SELECT id, name FROM category ORDER BY name ASC";
    private static final String GET_CATEGORY_BY_ID = "SELECT id, name FROM category WHERE id = ?";
    private static final String DELETE_CATEGORY = "DELETE FROM category WHERE id = ?";
    private static final String GET_MATCH_DETAILS = """
        SELECT
            m.id AS match_id,
            m.moves AS moves,
            m.created_at AS created_at,
            c.id AS category_id,
            c.name AS category_name,
            p1.id AS p1_id,
            p1.login AS p1_login,
            p1.elo AS p1_elo,
            p2.id AS p2_id,
            p2.login AS p2_login,
            p2.elo AS p2_elo,
            w.id AS winner_id,
            w.login AS winner_login
        FROM match m
        JOIN player p1 ON m.player1 = p1.id
        JOIN player p2 ON m.player2 = p2.id
        LEFT JOIN player w ON m.winner = w.id
        LEFT JOIN category c ON m.category_id = c.id
        WHERE m.id = ?
        """;

    private final Connection connection;

    /**
     * Initializes database, schema, and default category.
     */
    public DataBase() throws SQLException {
        createDatabaseIfNotExists();
        this.connection = getConnection();
        createTablesIfNotExist();
        ensureSchemaUpgrades();
        ensureDefaultCategory();
    }

    private static String envOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private void createDatabaseIfNotExists() throws SQLException {
        String defaultUrl = String.format("jdbc:postgresql://%s:%s/postgres", HOST, PORT);

        try (Connection baseConnection = DriverManager.getConnection(defaultUrl, USER, PASSWORD);
             Statement stmt = baseConnection.createStatement()) {

            String checkDb = "SELECT 1 FROM pg_database WHERE datname = ?";
            try (PreparedStatement pstmt = baseConnection.prepareStatement(checkDb)) {
                pstmt.setString(1, DB_NAME);
                ResultSet rs = pstmt.executeQuery();

                if (!rs.next()) {
                    String createDb = "CREATE DATABASE " + DB_NAME;
                    stmt.executeUpdate(createDb);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            throw e;
        }
    }

    private Connection getConnection() throws SQLException {
        String url = String.format("jdbc:postgresql://%s:%s/%s", HOST, PORT, DB_NAME);
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    private void createTablesIfNotExist() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(CREATE_TABLES);
        }
    }

    private void ensureSchemaUpgrades() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("ALTER TABLE player ADD COLUMN IF NOT EXISTS role VARCHAR(16) DEFAULT 'PLAYER'");
            stmt.execute("UPDATE player SET role = 'PLAYER' WHERE role IS NULL");
            stmt.execute("ALTER TABLE match ADD COLUMN IF NOT EXISTS category_id INTEGER");
            stmt.execute("""
                DO $$
                BEGIN
                    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_match_category') THEN
                        ALTER TABLE match
                            ADD CONSTRAINT fk_match_category
                            FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL;
                    END IF;
                END $$;
                """);
        }
    }

    private void ensureDefaultCategory() throws SQLException {
        String checkSql = "SELECT 1 FROM category WHERE name = ?";
        try (PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setString(1, "Classic");
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                return;
            }
        }

        String insertSql = "INSERT INTO category (name) VALUES (?)";
        try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
            insert.setString(1, "Classic");
            insert.executeUpdate();
        }
    }

    public Category getDefaultCategory() throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement("SELECT id, name FROM category WHERE name = ?")) {
            pstmt.setString(1, "Classic");
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Category(rs.getInt("id"), rs.getString("name"));
            }
        }
        List<Category> categories = getCategories();
        return categories.isEmpty() ? null : categories.get(0);
    }

    public PlayerData register(String login, String password) throws SQLException {
        String sql = REGISTER_PLAYER;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, login);
            pstmt.setString(2, PasswordHasher.hash(password));
            pstmt.executeUpdate();
            return login(login, password);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                return null;
            }
            throw e;
        }
    }

    public PlayerData login(String login, String password) throws SQLException {
        String sql = LOGIN_PLAYER;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, login);

            ResultSet rs = pstmt.executeQuery();
            if (!rs.next()) {
                return null;
            }

            int id = rs.getInt("id");
            String storedHash = rs.getString("password");
            if (!PasswordHasher.verify(password, storedHash)) {
                return null;
            }

            return getPlayerStats(id);
        }
    }

    public int addMatch(Match match) throws SQLException {
        String sql = match.getCategoryId() == null
            ? ADD_MATCH
            : ADD_MATCH_WITH_CATEGORY;

        connection.setAutoCommit(false);
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, match.getPlayer1().getId());
            pstmt.setInt(2, match.getPlayer2().getId());
            if (match.getWinner() != null) {
                pstmt.setInt(3, match.getWinner().getId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setInt(4, match.getMoves());
            if (match.getCategoryId() != null) {
                pstmt.setInt(5, match.getCategoryId());
            }

            ResultSet rs = pstmt.executeQuery();
            if (!rs.next()) {
                throw new SQLException("Unable to create match");
            }

            int matchId = rs.getInt("id");
            updatePlayerStats(match.getPlayer1(), match.getWinner());
            updatePlayerStats(match.getPlayer2(), match.getWinner());
            if (match.getWinner() != null && match.getLoser() != null) {
                updateElo(match.getWinner(), match.getLoser());
            }

            connection.commit();
            return matchId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void updatePlayerStats(PlayerData player, PlayerData winner) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(UPDATE_PLAYER_MATCHES)) {
            pstmt.setInt(1, player.getId());
            pstmt.executeUpdate();
            player.incrementMatches();
        }

        if (winner == null) {
            return;
        }

        if (winner.getId().equals(player.getId())) {
            try (PreparedStatement pstmtWin = connection.prepareStatement(UPDATE_PLAYER_WINS)) {
                pstmtWin.setInt(1, player.getId());
                pstmtWin.executeUpdate();
                player.incrementWins();
            }
        } else {
            try (PreparedStatement pstmtLoss = connection.prepareStatement(UPDATE_PLAYER_LOSSES)) {
                pstmtLoss.setInt(1, player.getId());
                pstmtLoss.executeUpdate();
                player.incrementLosses();
            }
        }
    }

    private void updateElo(PlayerData winner, PlayerData loser) throws SQLException {
        String updateElo = UPDATE_PLAYER_ELO;
        PlayerData.calculateNewElo(winner, loser);

        try (PreparedStatement pstmt = connection.prepareStatement(updateElo)) {
            pstmt.setInt(1, winner.getElo());
            pstmt.setInt(2, winner.getId());
            pstmt.executeUpdate();

            pstmt.setInt(1, loser.getElo());
            pstmt.setInt(2, loser.getId());
            pstmt.executeUpdate();
        }
    }

    public PlayerData getPlayerStats(int playerId) throws SQLException {
        String sql = GET_PLAYER_STATS;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, playerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String login = rs.getString("login");
                int elo = rs.getInt("elo");
                int wins = rs.getInt("wins");
                int losses = rs.getInt("losses");
                int matches = rs.getInt("matches");
                Role role = Role.fromDb(rs.getString("role"));

                return new PlayerData(playerId, login, elo, wins, losses, matches, role);
            }
            return null;
        }
    }

    public List<PlayerData> getAllPlayers() throws SQLException {
        List<PlayerData> players = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(GET_ALL_PLAYERS)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String login = rs.getString("login");
                int elo = rs.getInt("elo");
                int wins = rs.getInt("wins");
                int losses = rs.getInt("losses");
                int matches = rs.getInt("matches");
                Role role = Role.fromDb(rs.getString("role"));
                players.add(new PlayerData(id, login, elo, wins, losses, matches, role));
            }
        }
        return players;
    }

    public void updateUserRole(String login, Role role) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(UPDATE_PLAYER_ROLE)) {
            pstmt.setString(1, role.name());
            pstmt.setString(2, login);
            pstmt.executeUpdate();
        }
    }

    public boolean hasAdmin() throws SQLException {
        String sql = "SELECT 1 FROM player WHERE role = 'ADMIN' LIMIT 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        }
    }

    public Map<String, Integer> getLeaderboard() throws SQLException {
        String sql = GET_LEADERBOARD;
        Map<String, Integer> list = new LinkedHashMap<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.put(rs.getString("login"), rs.getInt("elo"));
            }
        }
        return list;
    }

    public Category createCategory(String name) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(ADD_CATEGORY)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Category(rs.getInt("id"), name);
            }
        }
        throw new SQLException("Unable to create category");
    }

    public List<Category> getCategories() throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(GET_CATEGORIES)) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
        }
        return list;
    }

    public Category getCategoryById(int id) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(GET_CATEGORY_BY_ID)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Category(rs.getInt("id"), rs.getString("name"));
            }
        }
        return null;
    }

    public void deleteCategory(int id) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(DELETE_CATEGORY)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public MatchDetails getMatchDetails(int matchId) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(GET_MATCH_DETAILS)) {
            pstmt.setInt(1, matchId);
            ResultSet rs = pstmt.executeQuery();
            if (!rs.next()) {
                return null;
            }

            Integer categoryId = rs.getObject("category_id") == null ? null : rs.getInt("category_id");
            String categoryName = rs.getString("category_name");
            Integer winnerId = rs.getObject("winner_id") == null ? null : rs.getInt("winner_id");
            String winnerLogin = rs.getString("winner_login");

            return new MatchDetails(
                rs.getInt("match_id"),
                rs.getInt("moves"),
                rs.getTimestamp("created_at"),
                categoryId,
                categoryName,
                rs.getInt("p1_id"),
                rs.getString("p1_login"),
                rs.getInt("p1_elo"),
                rs.getInt("p2_id"),
                rs.getString("p2_login"),
                rs.getInt("p2_elo"),
                winnerId,
                winnerLogin
            );
        }
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
