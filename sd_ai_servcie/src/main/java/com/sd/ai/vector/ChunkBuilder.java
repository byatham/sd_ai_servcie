package com.sd.ai.vector;

public class ChunkBuilder {

    public static String buildChunk(GrievanceOfficerRow row) {
        return "Branch Name: " + safe(row.getBranchName()) +
                ", Branch Code: " + safe(row.getBranchCode()) +
                ", Zone: " + safe(row.getZone()) +
                ", Division: " + safe(row.getDivision()) +
                ", Officer Name: " + safe(row.getOfficerName()) +
                ", Designation: " + safe(row.getDesignation()) +
                ", Phone: " + safe(row.getPhone()) +
                ", Email: " + safe(row.getEmail());
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}