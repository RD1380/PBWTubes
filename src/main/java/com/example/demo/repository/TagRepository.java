package com.example.demo.repository;

import com.example.demo.models.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class TagRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Tag> tagRowMapper = (rs, rowNum) -> new Tag(
            rs.getString("id_tag"), rs.getString("tag_name")
    );

    public boolean existsByName(String tagName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tags WHERE LOWER(tag_name) = LOWER(?)", Integer.class, tagName);
        return count != null && count > 0;
    }

    public void save(Tag tag) {
        String sql = "INSERT INTO tags (id_tag, tag_name) VALUES (?, ?)";
        jdbcTemplate.update(sql, tag.getId(), tag.getTagName());
    }

    // ==========================================================================================================================
    // Admin: Daftar tag dengan sorting A-Z / Z-A
    public List<Tag> findAllSorted(String direction) {

        String dir = "desc".equalsIgnoreCase(direction) ? "DESC" : "ASC";
        String sql = "SELECT id_tag, tag_name FROM tags ORDER BY tag_name " + dir;
        
        return jdbcTemplate.query(sql, tagRowMapper);
    }

    // =======================================================================================================================
    // Mengambil daftar tag yang dimiliki oleh suatu postingan
    public List<Tag> findByPostId(String idPost) {

        String sql = "SELECT t.id_tag, t.tag_name FROM tags t " +
                     "JOIN post_tags pt ON t.id_tag = pt.id_tag " +
                     "WHERE pt.id_post = ? ORDER BY t.tag_name ASC";
        
                     return jdbcTemplate.query(sql, tagRowMapper, idPost);
    }

    // =========================================================================================================================
    // Admin: Hapus tag beserta relasinya di post_tags
    public void deleteById(String idTag) {
        jdbcTemplate.update("DELETE FROM post_tags WHERE id_tag = ?", idTag);
        jdbcTemplate.update("DELETE FROM tags WHERE id_tag = ?", idTag);
    }

    // =========================================================================================================================
    // Statistik penggunaan tag untuk top 10 tag)
    public Map<String, Integer> getTagUsageStats(Integer limit) {
        Map<String, Integer> stats = new LinkedHashMap<>();

        if (limit != null && limit > 0) {
            String sql = "SELECT t.tag_name, COUNT(pt.id_post) AS total " +
                         "FROM tags t LEFT JOIN post_tags pt ON t.id_tag = pt.id_tag " +
                         "GROUP BY t.id_tag, t.tag_name ORDER BY total DESC LIMIT ?";

            jdbcTemplate.query(sql, rs -> {stats.put(rs.getString("tag_name"), rs.getInt("total"));}, limit);
        }
        else {
            String sql = "SELECT t.tag_name, COUNT(pt.id_post) AS total " +
                         "FROM tags t LEFT JOIN post_tags pt ON t.id_tag = pt.id_tag " +
                         "GROUP BY t.id_tag, t.tag_name ORDER BY total DESC";
            
            jdbcTemplate.query(sql, rs -> {stats.put(rs.getString("tag_name"), rs.getInt("total"));});
        }
        return stats;
    }
}