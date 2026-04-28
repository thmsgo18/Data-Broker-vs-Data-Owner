package com.brokenvsowner.api.model;

import java.util.List;

/**
 * One entry in the POST /executions/{appId}/latest response.
 * Indicates whether an option is a solution and provides its explanation.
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
