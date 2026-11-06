package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.ApiResponse;
import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.dto.VoucherListResponse;
import com.epam.finaltask.service.VoucherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherRestController {
    private final VoucherService voucherService;

    public VoucherRestController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping
    public ResponseEntity<VoucherListResponse> returnVouchers(){
        List<VoucherDTO> allVouchers = voucherService.getAllVouchers();
        VoucherListResponse listResponse = new VoucherListResponse(allVouchers);
        return ResponseEntity.ok(listResponse);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<VoucherListResponse> returnVouchersById(@PathVariable UUID id){
        List<VoucherDTO> vouchersByUserId = voucherService.getVouchersByUser_Id(String.valueOf(id));
        VoucherListResponse response = new VoucherListResponse(vouchersByUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping()
    public ResponseEntity<ApiResponse<VoucherDTO>> create(@RequestBody VoucherDTO voucher){
        VoucherDTO voucherDTO = voucherService.create(voucher);
        ApiResponse<VoucherDTO> apiResponse = new ApiResponse<>(
                HttpStatus.OK,
                "Voucher is successfully created",
                voucherDTO
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<VoucherDTO>> update(@PathVariable("id") String id, @RequestBody VoucherDTO voucherDTO){
        VoucherDTO newVoucherDTO = voucherService.update(id, voucherDTO);
        ApiResponse<VoucherDTO> response = new ApiResponse<>(
                HttpStatus.OK,
                "Voucher is successfully updated",
                newVoucherDTO
        );
        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{id}/voucher-status")
    public ResponseEntity<ApiResponse<VoucherDTO>> updateVoucherStatus(@PathVariable("id") String id, @RequestBody VoucherDTO voucherDTO){
        VoucherDTO newVoucherDTO = voucherService.update(id, voucherDTO);
        ApiResponse<VoucherDTO> response = new ApiResponse<>(
                HttpStatus.OK,
                "Voucher status is successfully changed",
                newVoucherDTO
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<VoucherDTO>> changeHotStatus(@PathVariable("id") String id, @RequestBody VoucherDTO voucherDTO){
        VoucherDTO newVoucherDTO = voucherService.changeHotStatus(id, voucherDTO);
        ApiResponse<VoucherDTO> response = new ApiResponse<>(
                HttpStatus.OK,
                "Voucher status is successfully changed",
                newVoucherDTO
        );
        return ResponseEntity.ok(response);
    }




    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<VoucherDTO>> delete(@PathVariable String id){
        voucherService.delete(id);
        ApiResponse<VoucherDTO> response = new ApiResponse<>(
                HttpStatus.OK,
                "Voucher with Id " + id + " has been deleted",
                null
        );
        return ResponseEntity.ok(response);
    }



	
}
