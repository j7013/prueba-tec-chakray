package com.chakray.userapi.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Direccionn
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Address {
    private Integer id;
    private String name;
    private String street;
    private String country_code;
}
