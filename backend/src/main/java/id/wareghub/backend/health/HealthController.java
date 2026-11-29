package id.wareghub.backend.health;

import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                      // class ini menerima request HTTP dan mengembalikan JSON
public class HealthController {

    private final JdbcTemplate jdbc; // alat untuk menjalankan SQL mentah (mirip DB::select)

    // Spring otomatis mengisi parameter ini (constructor injection)
    public HealthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/health")       // route: GET /api/health
    public Map<String, String> health() {
        String database;
        try {
            jdbc.queryForObject("SELECT 1", Integer.class);   // query paling ringan untuk tes koneksi
            database = "UP";
        } catch (DataAccessException e) {
            database = "DOWN";
        }
        return Map.of("status", "UP", "database", database);  // otomatis jadi JSON
    }
}