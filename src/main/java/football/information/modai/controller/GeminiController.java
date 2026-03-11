package football.information.modai.controller;

import football.information.modai.model.AIAnalysis;
import football.information.modai.service.GeminiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class GeminiController {
    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/{fixtureId}")
    public ResponseEntity<?> getAIAnalysisByFixture(@PathVariable Integer fixtureId) {
        try {
            AIAnalysis aiAnalysisResponse = geminiService.generateAnalysis(fixtureId);

            if (ObjectUtils.isEmpty(aiAnalysisResponse)) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no AI generation
            }

            return ResponseEntity.ok(aiAnalysisResponse.getAnalysis()); // Return 200 OK with AI generation
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
