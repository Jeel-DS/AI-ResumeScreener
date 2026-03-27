package com.resumescreener.observer;

import com.resumescreener.model.ScreeningResult;
import java.util.List;

/**
 * Observer interface for screening events.
 * Demonstrates: Observer Pattern, Interface
 */
public interface ScreeningObserver {
    /**
     * Called each time a candidate is scored.
     */
    void onCandidateScored(ScreeningResult result);

    /**
     * Called once when all candidates have been processed.
     */
    void onScreeningComplete(List<ScreeningResult> allResults);

    /**
     * Called when an error occurs while processing a specific candidate.
     */
    void onError(String candidateFilePath, Exception e);
}
