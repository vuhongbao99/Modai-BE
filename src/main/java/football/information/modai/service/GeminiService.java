package football.information.modai.service;

import football.information.modai.model.AIAnalysis;

public interface GeminiService {
    AIAnalysis generateAnalysis(Integer fixtureId);
}
