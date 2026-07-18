package com.example.session12.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyExportResponse {

    private Long supplyId;

    private String supplyName;

    private Long totalExportQuantity;

}
