package com.example.demo.repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import com.example.demo.models.Post;

@Repository
public class PostRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Post> postRowMapper = (rs, rowNum) -> {
        Date created = rs.getDate("created_date");
        LocalDate createdDate = (created != null) ? created.toLocalDate() : null;
        return new Post(
                rs.getString("id_post"),
                rs.getString("id_user"),
                rs.getString("image_url"),
                rs.getString("description"),
                createdDate
        );
    };

    public void save(Post post) {
        String sql = "INSERT INTO posts (id_post, id_user, image_url, description, created_date) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(
                sql, post.getId(), post.getIdUser(), post.getImageUrl(),
                post.getDescription(), Date.valueOf(post.getCreatedDate())
        );
    }

    public void savePostTags(String idPost, List<String> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) return;
        String sql = "INSERT INTO post_tags (id_post, id_tag) VALUES (?, ?)";
        for (String idTag : tagIds) {
            jdbcTemplate.update(sql, idPost, idTag);
        }
    }

    public void replacePostTags(String idPost, List<String> tagIds) {
        jdbcTemplate.update("DELETE FROM post_tags WHERE id_post = ?", idPost);
        savePostTags(idPost, tagIds);
    }

    public Optional<Post> findById(String idPost) {
        String sql = "SELECT id_post, id_user, image_url, description, created_date FROM posts WHERE id_post = ?";
        List<Post> list = jdbcTemplate.query(sql, postRowMapper, idPost);
        return list.stream().findFirst();
    }

    public List<Post> findByUserId(String idUser) {
        String sql = "SELECT id_post, id_user, image_url, description, created_date FROM posts " +
                     "WHERE id_user = ? ORDER BY created_date DESC, id_post DESC";
        return jdbcTemplate.query(sql, postRowMapper, idUser);
    }

    // ==========================================================================================================================
    // Dashboard: Pagination + Sorting + Opsional Filter Tag
    public List<Post> findDashboardPosts(String tagKeyword, int limit, int offset, String direction) {

        String dir = "asc".equalsIgnoreCase(direction) ? "ASC" : "DESC";

        if (tagKeyword != null && !tagKeyword.trim().isEmpty()) {
            String like = "%" + tagKeyword.trim().toLowerCase() + "%";
            String sql = "SELECT DISTINCT p.id_post, p.id_user, p.image_url, p.description, p.created_date " +
                         "FROM posts p " +
                         "JOIN post_tags pt ON p.id_post = pt.id_post " +
                         "JOIN tags t ON pt.id_tag = t.id_tag " +
                         "WHERE LOWER(t.tag_name) LIKE ? " +
                         "ORDER BY p.created_date " + dir + ", p.id_post " + dir + " LIMIT ? OFFSET ?";

            return jdbcTemplate.query(sql, postRowMapper, like, limit, offset);
        }

        String sql = "SELECT id_post, id_user, image_url, description, created_date FROM posts " +
                     "ORDER BY created_date " + dir + ", id_post " + dir + " LIMIT ? OFFSET ?";

        return jdbcTemplate.query(sql, postRowMapper, limit, offset);
    }

    public int countDashboardPosts(String tagKeyword) {
        if (tagKeyword != null && !tagKeyword.trim().isEmpty()) {

            String like = "%" + tagKeyword.trim().toLowerCase() + "%";
            String sql = "SELECT COUNT(DISTINCT p.id_post) FROM posts p " +
                         "JOIN post_tags pt ON p.id_post = pt.id_post " +
                         "JOIN tags t ON pt.id_tag = t.id_tag " +
                         "WHERE LOWER(t.tag_name) LIKE ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, like);
            
            return count != null ? count : 0;
        }
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM posts", Integer.class);
        
        return count != null ? count : 0;
    }

    public void updateDescription(String idPost, String description) {

        jdbcTemplate.update("UPDATE posts SET description = ? WHERE id_post = ?", description, idPost);
    }

    public void deleteById(String idPost) {
        
        jdbcTemplate.update("DELETE FROM post_tags WHERE id_post = ?", idPost);
        jdbcTemplate.update("DELETE FROM post_likes WHERE id_post = ?", idPost);
        jdbcTemplate.update("DELETE FROM comments WHERE id_post = ?", idPost);
        jdbcTemplate.update("DELETE FROM posts WHERE id_post = ?", idPost);
    }
}