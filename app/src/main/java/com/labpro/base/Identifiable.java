package com.labpro.base;

public interface Identifiable<ID> {
    ID getID();
    void setID(ID newID);
}
