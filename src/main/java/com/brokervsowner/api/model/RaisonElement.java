package com.brokervsowner.api.model;

import java.util.ArrayList;
import java.util.List;

public class RaisonElement {
    private String id;
    private String label;
    private List<RaisonParameter> parameters; // null = not serialized by Gson (parameter-less element)

    public RaisonElement() {
        this.parameters = null;
    }

    /** Constructor for an element WITHOUT parameters (e.g. get_an_offer) */
    public RaisonElement(String id) {
        this.id = id;
        this.parameters = null; // Gson will not include "parameters" in the JSON
    }

    public RaisonElement(String id, List<RaisonParameter> parameters) {
        this.id = id;
        this.parameters = parameters;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public List<RaisonParameter> getParameters() { return parameters; }
    public void setId(String id) { this.id = id; }
    public void setLabel(String label) { this.label = label; }
    public void setParameters(List<RaisonParameter> parameters) { this.parameters = parameters; }

    public void addParameter(String name, Object value) {
        if (this.parameters == null) {
            this.parameters = new ArrayList<>();
        }
        this.parameters.add(new RaisonParameter(name, value));
    }
}
