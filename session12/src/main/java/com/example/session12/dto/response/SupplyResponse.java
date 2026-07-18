package com.example.session12.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplyResponse {

    private Long id;

    private String name;

    private String specification;

    private String provider;

    private String unit;

    private Integer quantity;
}
