package com.example.session12.service;

import com.example.session12.dto.request.CreateSupplyRequest;
import com.example.session12.dto.request.QuantityRequest;
import com.example.session12.dto.request.UpdateSupplyRequest;
import com.example.session12.dto.response.DailyExportResponse;
import com.example.session12.dto.response.SupplyResponse;
import com.example.session12.dto.response.TopExportResponse;

import java.util.List;

public interface SupplyService {

    SupplyResponse create(CreateSupplyRequest request);

    SupplyResponse update(Long id, UpdateSupplyRequest request);

    void delete(Long id);

    List<SupplyResponse> findAll();

    List<SupplyResponse> search(String name);

    void export(Long id, QuantityRequest request);

    void importSupply(Long id, QuantityRequest request);

    List<DailyExportResponse> dailyExport();

    TopExportResponse topExport();

}
