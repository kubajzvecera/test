package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.mapper.OrganizerMapper;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrganizerSqlDao implements IOrganizerDao {

    private static final String SELECT = """
            SELECT id, name, email, phone
            FROM ORGANIZER
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public OrganizerSqlDao() {
        this(Database.getInstance());
    }

    public OrganizerSqlDao(Database database) {
        this(database, null);
    }

    public OrganizerSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Organizer organizer) {
        OrganizerEntity entity = OrganizerMapper.toEntity(organizer);
        try {
            database.update("""
                    MERGE INTO ORGANIZER (id, name, email, phone) KEY(id)
                    VALUES (?, ?, ?, ?)
                    """,
                    entity.getId(), entity.getName(), entity.getEmail(), entity.getPhone()
            );
            if (identityMap != null) {
                identityMap.put(Organizer.class, organizer.getId(), organizer);
            }
        } catch (SQLException e) {
            throw new RuntimeException("OrganizerSqlDao.save failed for " + organizer, e);
        }
    }

    @Override
    public Organizer findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Organizer.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Organizer loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("OrganizerSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public List<Organizer> findAll() {
        List<Organizer> organizers = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " ORDER BY id");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Organizer loaded = OrganizerMapper.toDomain(mapRow(rs));
                Organizer organizer = identityMap != null
                        ? identityMap.get(Organizer.class, loaded.getId(), () -> loaded)
                        : loaded;
                organizers.add(organizer);
            }
        } catch (SQLException e) {
            throw new RuntimeException("OrganizerSqlDao.findAll failed", e);
        }
        return organizers;
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM ORGANIZER");
        } catch (SQLException e) {
            throw new RuntimeException("OrganizerSqlDao.deleteAll failed", e);
        }
    }

    private Organizer readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            Organizer organizer = OrganizerMapper.toDomain(mapRow(rs));
            if (identityMap != null) {
                identityMap.put(Organizer.class, organizer.getId(), organizer);
            }
            return organizer;
        }
    }

    private OrganizerEntity mapRow(ResultSet rs) throws SQLException {
        return new OrganizerEntity(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone")
        );
    }
}
