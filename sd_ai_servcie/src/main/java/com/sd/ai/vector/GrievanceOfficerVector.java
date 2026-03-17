package com.sd.ai.vector;

import com.pgvector.PGvector;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "grievance_officer_vector")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrievanceOfficerVector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pdfName;

    private Integer rowNo;

    private String slNo;

    private String zone;

    private String division;

    private String branchName;

    private String branchCode;

    private String officerName;

    private String designation;

    private String phone;

    private String email;

    @Column(columnDefinition = "TEXT")
    private String chunkText;

   /* @Column(columnDefinition = "jsonb")
    private String metadata;

   @Column(name = "embedding", columnDefinition = "vector(1024)")
   private PGvector embedding;*/
}