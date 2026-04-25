package com.brokenvsowner.api.model;

import java.util.ArrayList;
import java.util.List;

public class RaisonElement {
    private String id;
    private String label;
    private List<RaisonParameter> parameters; // null = pas sérialisé par Gson (élément sans paramètre)

    public RaisonElement() {
        this.parameters = null;
    }

    /** Constructeur pour un élément SANS paramètre (ex: get_an_offer) */
    public RaisonElement(String id) {
        this.id = id;
        this.parameters = null; // Gson n'inclura pas "parameters" dans le JSON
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
