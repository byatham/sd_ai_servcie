package com.sd.ai.vector;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrievanceOfficerVectorRepository extends JpaRepository<GrievanceOfficerVector, Long> {

    @Modifying
    @Query(value = """
        INSERT INTO grievance_officer_vector
        (pdf_name, row_no, sl_no, zone, division, branch_name, branch_code,
         officer_name, designation, phone, email, chunk_text, embedding)
        VALUES
        (:pdfName, :rowNo, :slNo, :zone, :division, :branchName, :branchCode,
         :officerName, :designation, :phone, :email, :chunkText, CAST(:embedding AS vector))
        """, nativeQuery = true)
    void insertVector(
            @Param("pdfName") String pdfName,
            @Param("rowNo") Integer rowNo,
            @Param("slNo") String slNo,
            @Param("zone") String zone,
            @Param("division") String division,
            @Param("branchName") String branchName,
            @Param("branchCode") String branchCode,
            @Param("officerName") String officerName,
            @Param("designation") String designation,
            @Param("phone") String phone,
            @Param("email") String email,
            @Param("chunkText") String chunkText,
            @Param("embedding") String embedding
    );

    Optional<GrievanceOfficerVector> findFirstByBranchCodeIgnoreCase(String branchCode);

    Optional<GrievanceOfficerVector> findFirstByBranchNameIgnoreCase(String branchName);

    List<GrievanceOfficerVector> findByBranchNameContainingIgnoreCase(String branchName);

    List<GrievanceOfficerVector> findByDivisionContainingIgnoreCase(String division);
}
