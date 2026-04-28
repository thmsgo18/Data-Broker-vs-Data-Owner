package com.brokenvsowner.api.model;

/** Represents a Raison option (a possible decision) identified by its ID. */
public class RaisonOption {
    private String id;
    private String label;

    public RaisonOption() {}

    public RaisonOption(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public void setId(String id) { this.id = id; }
    public void setLabel(String label) { this.label = label; }
}
