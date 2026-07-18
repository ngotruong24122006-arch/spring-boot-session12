package com.example.session12.service.impl;

import com.example.session12.entity.Supply;
import com.example.session12.entity.Transaction;
import com.example.session12.entity.TransactionType;
import com.example.session12.exception.BadRequestException;
import com.example.session12.exception.ResourceNotFoundException;
import com.example.session12.repository.SupplyRepository;
import com.example.session12.repository.TransactionRepository;
import com.example.session12.service.SupplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.example.session12.dto.request.CreateSupplyRequest;
import com.example.session12.dto.request.QuantityRequest;
import com.example.session12.dto.request.UpdateSupplyRequest;
import com.example.session12.dto.response.DailyExportResponse;
import com.example.session12.dto.response.SupplyResponse;
import com.example.session12.dto.response.TopExportResponse;

import java.util.List;

@Service
@Slf4j
public class SupplyServiceImpl implements SupplyService {

    private final SupplyRepository supplyRepository;
    private final TransactionRepository transactionRepository;

    public SupplyServiceImpl(SupplyRepository supplyRepository, TransactionRepository transactionRepository) {
        this.supplyRepository = supplyRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public SupplyResponse create(CreateSupplyRequest request) {

        Supply supply = Supply.builder()
                .name(request.getName())
                .specification(request.getSpecification())
                .provider(request.getProvider())
                .unit(request.getUnit())
                .build();

        supplyRepository.save(supply);

        log.info("Đã tạo mới vật tư: {} với ID: {}", supply.getName(), supply.getId());

        return SupplyResponse.builder()
                .id(supply.getId())
                .name(supply.getName())
                .specification(supply.getSpecification())
                .provider(supply.getProvider())
                .unit(supply.getUnit())
                .quantity(supply.getQuantity())
                .build();
    }

    @Override
    public SupplyResponse update(Long id, UpdateSupplyRequest request) {

        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vật tư"));

        supply.setName(request.getName());
        supply.setSpecification(request.getSpecification());
        supply.setProvider(request.getProvider());

        supplyRepository.save(supply);

        return SupplyResponse.builder()
                .id(supply.getId())
                .name(supply.getName())
                .specification(supply.getSpecification())
                .provider(supply.getProvider())
                .unit(supply.getUnit())
                .quantity(supply.getQuantity())
                .build();
    }

    @Override
    public void delete(Long id) {

        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vật tư"));

        supply.setIsDeleted(true);

        supplyRepository.save(supply);
    }

    @Override
    public List<SupplyResponse> findAll() {

        List<SupplyResponse> list = supplyRepository.findByIsDeletedFalse()
                .stream()
                .map(supply -> SupplyResponse.builder()
                        .id(supply.getId())
                        .name(supply.getName())
                        .specification(supply.getSpecification())
                        .provider(supply.getProvider())
                        .unit(supply.getUnit())
                        .quantity(supply.getQuantity())
                        .build())
                .toList();

        log.debug("Số lượng vật tư: {}", list.size());

        return list;
    }

    @Override
    public List<SupplyResponse> search(String name) {

        List<SupplyResponse> list = supplyRepository
                .findByNameContainingIgnoreCaseAndIsDeletedFalse(name)
                .stream()
                .map(supply -> SupplyResponse.builder()
                        .id(supply.getId())
                        .name(supply.getName())
                        .specification(supply.getSpecification())
                        .provider(supply.getProvider())
                        .unit(supply.getUnit())
                        .quantity(supply.getQuantity())
                        .build())
                .toList();

        if (list.isEmpty()) {
            log.info("Không tìm thấy vật tư nào khớp với từ khóa: {}", name);
        }

        return list;
    }

    @Override
    public void export(Long id, QuantityRequest request) {

        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Không tìm thấy vật tư"));

        if (supply.getQuantity() < request.getAmount()) {

            log.error("Thất bại khi xuất kho ID {}: Yêu cầu {}, hiện có {}",
                    id,
                    request.getAmount(),
                    supply.getQuantity());

            throw new BadRequestException("Số lượng tồn kho không đủ để xuất");
        }

        supply.setQuantity(supply.getQuantity() - request.getAmount());

        supplyRepository.save(supply);

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(TransactionType.EXPORT)
                .supply(supply)
                .build();

        transactionRepository.save(transaction);

        log.info("Xuất kho vật tư {} số lượng {}", supply.getName(), request.getAmount());
    }

    @Override
    public void importSupply(Long id, QuantityRequest request) {

        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Không tìm thấy vật tư"));

        Integer oldQuantity = supply.getQuantity();

        supply.setQuantity(oldQuantity + request.getAmount());

        supplyRepository.save(supply);

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(TransactionType.IMPORT)
                .supply(supply)
                .build();

        transactionRepository.save(transaction);

        log.info("Nhập kho ID {}, số lượng +{}, tồn cũ {}",
                id,
                request.getAmount(),
                oldQuantity);
    }

    @Override
    public List<DailyExportResponse> dailyExport() {

        log.info("Bắt đầu thống kê xuất kho trong ngày");

        long start = System.currentTimeMillis();

        List<DailyExportResponse> result =
                transactionRepository.dailyExport();

        long end = System.currentTimeMillis();

        log.info("Hoàn thành thống kê trong {} ms", end - start);

        return result;
    }

    @Override
    public TopExportResponse topExport() {

        List<TopExportResponse> list =
                transactionRepository.topExport();

        if (list.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Chưa có dữ liệu giao dịch để thống kê");
        }

        return list.get(0);
    }
}
