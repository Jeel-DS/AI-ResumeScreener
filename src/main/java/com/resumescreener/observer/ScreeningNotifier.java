package com.resumescreener.observer;

import com.resumescreener.model.ScreeningResult;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract observable base. Maintains list of observers and notifies them.
 * Demonstrates: Observer Pattern, Abstract Class, Inheritance
 */
public abstract class ScreeningNotifier {

    private final List<ScreeningObserver> observers = new ArrayList<>();

    public void addObserver(ScreeningObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(ScreeningObserver observer) {
        observers.remove(observer);
    }

    protected void notifyScored(ScreeningResult result) {
        for (ScreeningObserver obs : observers) {
            obs.onCandidateScored(result);
        }
    }

    protected void notifyComplete(List<ScreeningResult> results) {
        for (ScreeningObserver obs : observers) {
            obs.onScreeningComplete(results);
        }
    }

    protected void notifyError(String filePath, Exception e) {
        for (ScreeningObserver obs : observers) {
            obs.onError(filePath, e);
        }
    }

    public int getObserverCount() {
        return observers.size();
    }
}
