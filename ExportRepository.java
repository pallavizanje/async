import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Repository;

@Repository
public class ExportRepository {

    private final JdbcTemplate jdbcTemplate;

    public ExportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void streamData(RowCallbackHandler handler) {

        jdbcTemplate.setFetchSize(5000);

        jdbcTemplate.query(
                "CALL export_procedure()",
                handler
        );
    }
}
