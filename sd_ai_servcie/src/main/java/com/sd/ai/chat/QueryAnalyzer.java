package com.sd.ai.chat;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class QueryAnalyzer {

    private static final Pattern BRANCH_CODE_PATTERN =
            Pattern.compile("\\bbranch\\s*code\\s*[:\\-]?\\s*([A-Za-z0-9]+)\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern BRANCH_NAME_PATTERN =
            Pattern.compile("\\b(?:branch\\s+details\\s+of|details\\s+of|of)\\s+([A-Za-z0-9\\- ]+)\\b", Pattern.CASE_INSENSITIVE);

    public QueryType detectQueryType(String question) {
        String q = question.toLowerCase();

        if (extractBranchCode(question) != null) {
            return QueryType.BRANCH_CODE;
        }

        if (q.contains("branch details") || q.contains("full branch details")) {
            return QueryType.BRANCH_NAME;
        }

        return QueryType.SEMANTIC;
    }

    public String extractBranchCode(String question) {
        Matcher matcher = BRANCH_CODE_PATTERN.matcher(question);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    public String extractBranchName(String question) {
        Matcher matcher = BRANCH_NAME_PATTERN.matcher(question);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        // fallback for exact branch names like AJMER-2
        String upper = question.toUpperCase();
        if (upper.contains("AJMER-2")) return "AJMER-2";
        if (upper.contains("AJMER-1")) return "AJMER-1";

        return null;
    }

    public enum QueryType {
        BRANCH_CODE,
        BRANCH_NAME,
        SEMANTIC
    }
}