package com.example.session12.controller;

import com.example.session12.dto.request.CreateSupplyRequest;
import com.example.session12.dto.request.QuantityRequest;
import com.example.session12.dto.request.UpdateSupplyRequest;
import com.example.session12.dto.response.ApiResponse;
import com.example.session12.dto.response.DailyExportResponse;
import com.example.session12.dto.response.SupplyResponse;
import com.example.session12.dto.response.TopExportResponse;
import com.example.session12.service.SupplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplies")
@RequiredArgsConstructor
public class SupplyController {

    private final SupplyService supplyService;

    @PostMapping
    public ResponseEntity<ApiResponse<SupplyResponse>> create(
            @Valid @RequestBody CreateSupplyRequest request) {

        SupplyResponse response = supplyService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<SupplyResponse>builder()
                        .success(true)
                        .message("Thêm vật tư thành công")
                        .data(response)
                        .error(null)
                        .status(HttpStatus.CREATED)
                        .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplyResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSupplyRequest request) {

        SupplyResponse response = supplyService.update(id, request);

        return ResponseEntity.ok(
                ApiResponse.<SupplyResponse>builder()
                        .success(true)
                        .message("Cập nhật vật tư thành công")
                        .data(response)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        supplyService.delete(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SupplyResponse>>> findAll() {

        List<SupplyResponse> response = supplyService.findAll();

        return ResponseEntity.ok(
                ApiResponse.<List<SupplyResponse>>builder()
                        .success(true)
                        .message("Danh sách vật tư")
                        .data(response)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<SupplyResponse>>> search(
            @RequestParam String name) {

        List<SupplyResponse> response = supplyService.search(name);

        return ResponseEntity.ok(
                ApiResponse.<List<SupplyResponse>>builder()
                        .success(true)
                        .message("Kết quả tìm kiếm")
                        .data(response)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

    @PatchMapping("/{id}/export")
    public ResponseEntity<ApiResponse<String>> export(
            @PathVariable Long id,
            @Valid @RequestBody QuantityRequest request) {

        supplyService.export(id, request);

        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .success(true)
                        .message("Xuất kho thành công")
                        .data(null)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

    @PatchMapping("/{id}/import")
    public ResponseEntity<ApiResponse<String>> importSupply(
            @PathVariable Long id,
            @Valid @RequestBody QuantityRequest request) {

        supplyService.importSupply(id, request);

        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .success(true)
                        .message("Nhập kho thành công")
                        .data(null)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

    @GetMapping("/statistics/daily-export")
    public ResponseEntity<ApiResponse<List<DailyExportResponse>>> dailyExport() {

        List<DailyExportResponse> response = supplyService.dailyExport();

        return ResponseEntity.ok(
                ApiResponse.<List<DailyExportResponse>>builder()
                        .success(true)
                        .message("Thống kê xuất kho hôm nay")
                        .data(response)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

    @GetMapping("/statistics/top-export")
    public ResponseEntity<ApiResponse<TopExportResponse>> topExport() {

        TopExportResponse response = supplyService.topExport();

        return ResponseEntity.ok(
                ApiResponse.<TopExportResponse>builder()
                        .success(true)
                        .message("Vật tư xuất kho nhiều nhất")
                        .data(response)
                        .error(null)
                        .status(HttpStatus.OK)
                        .build()
        );
    }

}
