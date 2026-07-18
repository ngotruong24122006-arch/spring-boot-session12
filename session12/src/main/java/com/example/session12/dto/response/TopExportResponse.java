package com.example.session12.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopExportResponse {

    private String topSupplyName;

    private Long totalExportQuantity;

}
