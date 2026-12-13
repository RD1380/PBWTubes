package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import com.example.demo.models.User;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
            rs.getString("id_user"), rs.getString("email"),
            rs.getString("username"), rs.getString("fullname"),
            rs.getString("password"), rs.getString("role")
    );

    public Optional<User> findByUsername(String username) {
        
        String sql = "SELECT id_user, email, username, fullname, password, role FROM users WHERE username = ?";
        List<User> list = jdbcTemplate.query(sql, userRowMapper, username);
        
        return list.stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        
        String sql = "SELECT id_user, email, username, fullname, password, role FROM users WHERE email = ?";
        List<User> list = jdbcTemplate.query(sql, userRowMapper, email);
        
        return list.stream().findFirst();
    }

    public Optional<User> findById(String idUser) {
        
        String sql = "SELECT id_user, email, username, fullname, password, role FROM users WHERE id_user = ?";
        List<User> list = jdbcTemplate.query(sql, userRowMapper, idUser);
        
        return list.stream().findFirst();
    }

    public boolean existsByUsername(String username) {
        
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username = ?", 
                                                    Integer.class, username);
        
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {

        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", 
                                                    Integer.class, email);
        
        return count != null && count > 0;
    }

    public void save(User user) {
       
        String sql = "INSERT INTO users (id_user, email, username, fullname, password, role) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(
                sql, user.getId(), user.getEmail(), user.getUsername(), user.getFullname(),
                user.getPassword(), user.getRole()
        );
    }

    // =========================================================================================================================
    // Admin: Cari berdasarkan nama lengkap / username + Sorting A-Z / Z-A
    public List<User> searchAndSort(String keyword, String sortBy, String direction) {
        
        String col = "fullname".equalsIgnoreCase(sortBy) ? "fullname" : "username";
        String dir = "desc".equalsIgnoreCase(direction) ? "DESC" : "ASC";

        if (keyword == null || keyword.trim().isEmpty()) {
            
            String sql = "SELECT id_user, email, username, fullname, password, role FROM users ORDER BY " + col + " " + dir;
            return jdbcTemplate.query(sql, userRowMapper);
        }

        String like = "%" + keyword.trim().toLowerCase() + "%";
        String sql = "SELECT id_user, email, username, fullname, password, role FROM users " +
                     "WHERE LOWER(fullname) LIKE ? OR LOWER(username) LIKE ? " +
                     "ORDER BY " + col + " " + dir;
       
        return jdbcTemplate.query(sql, userRowMapper, like, like);
    }

    public void deleteById(String idUser) {

        jdbcTemplate.update("DELETE FROM users WHERE id_user = ?", idUser);
    }
}