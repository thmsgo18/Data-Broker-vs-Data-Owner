package com.brokervsowner.api.model;

/** A named parameter attached to a {@link RaisonElement} (e.g. {@code Price=2300}). */
public class RaisonParameter {
    private String name;
    private Object value;

    public RaisonParameter() {}

    public RaisonParameter(String name, Object value) {
        this.name = name;
        this.value = value;
    }

    public String getName() { return name; }
    public Object getValue() { return value; }
    public void setName(String name) { this.name = name; }
    public void setValue(Object value) { this.value = value; }
}
