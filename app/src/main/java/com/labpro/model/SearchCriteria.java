package com.labpro.model;
import com.labpro.enums.Status;

public class SearchCriteria {
    private String keyword;
    private String type; // all, domestic, international
    private Status status;
    private String taxCode; // only for international shipments

    public SearchCriteria(String keyword, String type, Status status, String taxCode) {
        this.keyword = keyword;
        this.type = type;
        this.status = status;
        this.taxCode = taxCode;
    }

    public String getKeyword() { return keyword; }
    public String getType() { return type; }
    public Status getStatus() { return status; }
    public String getTaxCode() { return taxCode; }

    public void setKeyword(String keyword) { this.keyword = keyword; }
    public void setType(String type) { this.type = type; }
    public void setStatus(Status status) { this.status = status; }
    public void setTaxCode(String taxCode) { this.taxCode = taxCode; }
}
