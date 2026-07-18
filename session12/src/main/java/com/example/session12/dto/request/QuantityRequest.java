package com.example.session12.dto.request;

import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuantityRequest {

    @Min(value = 1,message = "Số lượng phải lớn hơn 0")
    private Integer amount;

}
