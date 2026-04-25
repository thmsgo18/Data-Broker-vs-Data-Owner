package com.brokenvsowner.api.model;

import java.util.List;

/**
 * Réponse du GET /executions/{appId}/latest
 * Contient la structure du projet Raison : les facts possibles et les options.
 */
public class RaisonStructure {
    private List<RaisonElement> elements;
    private List<RaisonOption> options;

    public List<RaisonElement> getElements() { return elements; }
    public List<RaisonOption> getOptions() { return options; }
    public void setElements(List<RaisonElement> elements) { this.elements = elements; }
    public void setOptions(List<RaisonOption> options) { this.options = options; }
}
