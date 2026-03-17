package com.sd.ai.vector;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GrievanceOfficerRow {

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
}
