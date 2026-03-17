package com.sd.ai.chat;

import com.sd.ai.vector.GrievanceOfficerVector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class VectorSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public VectorSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<GrievanceOfficerVector> searchSimilar(String vectorLiteral, int limit) {

        String sql = """
                SELECT id, pdf_name, row_no, sl_no, zone, division, branch_name, branch_code,
                       officer_name, designation, phone, email, chunk_text, metadata
                FROM grievance_officer_vector
                ORDER BY embedding <=> CAST(? AS vector)
                LIMIT ?
                """;

        RowMapper<GrievanceOfficerVector> rowMapper = (rs, rowNum) -> {
            GrievanceOfficerVector entity = new GrievanceOfficerVector();
            entity.setId(rs.getLong("id"));
            entity.setPdfName(rs.getString("pdf_name"));
            entity.setRowNo(rs.getInt("row_no"));
            entity.setSlNo(rs.getString("sl_no"));
            entity.setZone(rs.getString("zone"));
            entity.setDivision(rs.getString("division"));
            entity.setBranchName(rs.getString("branch_name"));
            entity.setBranchCode(rs.getString("branch_code"));
            entity.setOfficerName(rs.getString("officer_name"));
            entity.setDesignation(rs.getString("designation"));
            entity.setPhone(rs.getString("phone"));
            entity.setEmail(rs.getString("email"));
            entity.setChunkText(rs.getString("chunk_text"));
           // entity.setMetadata(rs.getString("metadata"));
            return entity;
        };

        return jdbcTemplate.query(sql, rowMapper, vectorLiteral, limit);
    }
}
