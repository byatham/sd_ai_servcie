package com.sd.ai.chat;

import com.sd.ai.vector.GrievanceOfficerVector;
import com.sd.ai.vector.GrievanceOfficerVectorRepository;
import com.sd.ai.vector.VectorService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionAnswerService {

    private final QueryAnalyzer queryAnalyzer;
    private final GrievanceOfficerVectorRepository grievanceOfficerRepository;
    private final VectorSearchRepository vectorSearchRepository;
    private final VectorService vectorService;
    private final LlmService llmService;

    public QuestionAnswerService(QueryAnalyzer queryAnalyzer,
                                 GrievanceOfficerVectorRepository grievanceOfficerRepository,
                                 VectorSearchRepository vectorSearchRepository,
                                 VectorService vectorService,
                                 LlmService llmService) {
        this.queryAnalyzer = queryAnalyzer;
        this.grievanceOfficerRepository = grievanceOfficerRepository;
        this.vectorSearchRepository = vectorSearchRepository;
        this.vectorService = vectorService;
        this.llmService = llmService;
    }

    public AskResponse askQuestion(String question) {
        QueryAnalyzer.QueryType queryType = queryAnalyzer.detectQueryType(question);

        return switch (queryType) {
            case BRANCH_CODE -> handleBranchCode(question);
            case BRANCH_NAME -> handleBranchName(question);
            case SEMANTIC -> handleSemantic(question);
        };
    }

    private AskResponse handleBranchCode(String question) {
        String branchCode = queryAnalyzer.extractBranchCode(question);


        Optional<GrievanceOfficerVector> result =
                grievanceOfficerRepository.findFirstByBranchCodeIgnoreCase(branchCode);

        return new AskResponse(question, result.toString());
    }

    private AskResponse handleBranchName(String question) {
        String branchName = queryAnalyzer.extractBranchName(question);

        if (branchName == null || branchName.isBlank()) {
            return new AskResponse(question, formatNotFound(question));
        }

        Optional<GrievanceOfficerVector> exact =
                grievanceOfficerRepository.findFirstByBranchNameIgnoreCase(branchName);

        if (exact.isPresent()) {
            return new AskResponse(question, formatBranchDetails(exact.get()));
        }

        List<GrievanceOfficerVector> partialMatches =
                grievanceOfficerRepository.findByBranchNameContainingIgnoreCase(branchName);

        if (!partialMatches.isEmpty()) {
            return new AskResponse(question, formatBranchList(partialMatches));
        }

        return new AskResponse(question, formatNotFound(question));
    }

    private String formatBranchDetails(GrievanceOfficerVector b) {
        return String.join(", ",
                "Branch Name: " + safe(b.getBranchName()),
                "Branch Code: " + safe(b.getBranchCode()),
                "Zone: " + safe(b.getZone()),
                "Division: " + safe(b.getDivision()),
                "Officer Name: " + safe(b.getOfficerName()),
                "Phone: " + safe(b.getPhone()),
                "Email: " + safe(b.getEmail())
        );
    }

    private String formatBranchList(List<GrievanceOfficerVector> branches) {
        StringBuilder sb = new StringBuilder("Matching Branches:\n\n");

        for (GrievanceOfficerVector b : branches) {
            sb.append("""
                    Branch Name  : %s
                    Branch Code  : %s
                    Division     : %s
                    Officer Name : %s
                    ----------------------------
                    """.formatted(
                    safe(b.getBranchName()),
                    safe(b.getBranchCode()),
                    safe(b.getDivision()),
                    safe(b.getOfficerName())
            ));
        }

        return sb.toString().trim();
    }


    private String formatNotFound(String question) {
        return "Sorry, I could not find matching branch information for: " + question;
    }

    private String safe(String value) {
        return (value == null || value.isBlank()) ? "Not Available" : value.trim();
    }

    private AskResponse handleSemantic(String question) {
        float[] queryEmbedding = vectorService.embed(question);
        String vectorLiteral = vectorService.toVectorLiteral(queryEmbedding);

        List<GrievanceOfficerVector> matches =
                vectorSearchRepository.searchSimilar(vectorLiteral, 3);

        if (matches == null || matches.isEmpty()) {
            return new AskResponse(question, formatNotFound(question));
        }

        String context = matches.stream()
                .map(GrievanceOfficerVector::getChunkText)
                .filter(chunk -> chunk != null && !chunk.isBlank())
                .reduce((a, b) -> a + "\n\n" + b)
                .orElse("");

        if (context.isBlank()) {
            return new AskResponse(question, formatNotFound(question));
        }

        String prompt = buildPrompt(question, context);
        String llmAnswer = llmService.ask(prompt);

        if (llmAnswer == null || llmAnswer.isBlank()) {
            return new AskResponse(question, formatNotFound(question));
        }

        return new AskResponse(question, normalizeAnswer(llmAnswer));    }

    private String buildPrompt(String question, String context) {
        return """
                You are a helpful assistant for a branch information chatbot.
                
                Answer using only the provided context.
                If the answer is not present in the context, say that the information is not available.
                Keep the answer concise, clear, and human-readable.
                Do not use markdown.
                Do not return JSON.
                Do not return HTML.
                
                User question:
                %s
                
                Available data:
                %s
                """.formatted(question, context);
    }

    private String normalizeAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            return "No information available.";
        }

        return answer
                .replace("\r", " ")
                .replace("\n", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}