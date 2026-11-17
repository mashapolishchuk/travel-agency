package com.epam.finaltask.dto.voucher;

import com.epam.finaltask.model.enums.VoucherStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoucherFilterDto {
    private VoucherStatus status;
}
