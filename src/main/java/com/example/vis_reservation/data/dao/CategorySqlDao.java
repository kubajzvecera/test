package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.mapper.CategoryMapper;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategorySqlDao implements ICategoryDao {

    private static final String SELECT = """
            SELECT id, name, category_format
            FROM CATEGORY
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public CategorySqlDao() {
        this(Database.getInstance());
    }

    public CategorySqlDao(Database database) {
        this(database, null);
    }

    public CategorySqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Category category) {
        CategoryEntity entity = CategoryMapper.toEntity(category);
        try {
            database.update("""
                    MERGE INTO CATEGORY (id, name, category_format) KEY(id)
                    VALUES (?, ?, ?)
                    """,
                    entity.getId(), entity.getName(), entity.getFormat()
            );
            if (identityMap != null) {
                identityMap.put(Category.class, category.getId(), category);
            }
        } catch (SQLException e) {
            throw new RuntimeException("CategorySqlDao.save failed for " + category, e);
        }
    }

    @Override
    public Category findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Category.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Category loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("CategorySqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public Category findByName(String name) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE LOWER(name) = LOWER(?)")) {
            stmt.setString(1, name);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("CategorySqlDao.findByName failed for " + name, e);
        }
    }

    @Override
    public List<Category> findAll() {
        List<Category> categories = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " ORDER BY id");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Category loaded = CategoryMapper.toDomain(mapRow(rs));
                Category category = identityMap != null
                        ? identityMap.get(Category.class, loaded.getId(), () -> loaded)
                        : loaded;
                categories.add(category);
            }
        } catch (SQLException e) {
            throw new RuntimeException("CategorySqlDao.findAll failed", e);
        }
        return categories;
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM CATEGORY");
        } catch (SQLException e) {
            throw new RuntimeException("CategorySqlDao.deleteAll failed", e);
        }
    }

    private Category readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            Category category = CategoryMapper.toDomain(mapRow(rs));
            if (identityMap != null) {
                identityMap.put(Category.class, category.getId(), category);
            }
            return category;
        }
    }

    private CategoryEntity mapRow(ResultSet rs) throws SQLException {
        return new CategoryEntity(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("category_format")
        );
    }
}
