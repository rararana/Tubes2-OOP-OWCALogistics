package com.labpro.model;

public class CustomsInfo {
    private String taxCode;
    private String documentPath;

    public CustomsInfo(){}

    public CustomsInfo(String taxCode, String documentPath) {
        this.taxCode = taxCode;
        this.documentPath = documentPath;
    }

    public String getTaxCode() { return taxCode; }
    public String getDocumentPath() { return documentPath; }

    public void setTaxCode(String taxCode) { this.taxCode = taxCode; }
    public void setDocumentPath(String documentPath) { this.documentPath = documentPath; } 
}
