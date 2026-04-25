package com.brokenvsowner.api.model;

import java.util.List;

/**
 * Un élément de la réponse du POST /executions/{appId}/latest
 * Indique si une option est solution et fournit l'explication.
 */
public class RaisonResult {
    private RaisonOption option;
    private List<String> explanation;
    private boolean isSolution;

    public RaisonOption getOption() { return option; }
    public List<String> getExplanation() { return explanation; }
    public boolean isSolution() { return isSolution; }
    public void setOption(RaisonOption option) { this.option = option; }
    public void setExplanation(List<String> explanation) { this.explanation = explanation; }
    public void setSolution(boolean solution) { isSolution = solution; }

    @Override
    public String toString() {
        return "[" + option.getLabel() + "] isSolution=" + isSolution +
               (explanation != null && !explanation.isEmpty() ? " | " + explanation.get(0) : "");
    }
}
