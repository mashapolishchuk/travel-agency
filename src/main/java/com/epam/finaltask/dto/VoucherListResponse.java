package com.epam.finaltask.dto;

import java.util.List;

public class VoucherListResponse {

    private List<VoucherDTO> results;

    public VoucherListResponse() {}

    public VoucherListResponse(List<VoucherDTO> results) {
        this.results = results;
    }

    public List<VoucherDTO> getResults() {
        return results;
    }

    public void setResults(List<VoucherDTO> results) {
        this.results = results;
    }
}