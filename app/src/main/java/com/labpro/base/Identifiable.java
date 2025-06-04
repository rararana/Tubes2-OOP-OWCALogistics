package com.labpro.base;

public interface Identifiable<ID> {
    ID getId();
    void setId(ID newID);
}
