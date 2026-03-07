package com.example.export.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.function.Consumer;

@Repository
public class ExportRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void streamProcedureRows(Consumer<ResultSet> rowConsumer) {
        jdbcTemplate.setFetchSize(5000); // stream large result sets
        jdbcTemplate.query("CALL export_procedure()", rs -> rowConsumer.accept(rs));
    }
}
