package com.community.vo.venue;

import com.community.common.enums.VenueStatus;
import com.community.common.enums.VenueType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VenueVO {

    private Long id;
    private String name;
    private VenueType type;
    private String location;
    private Integer capacity;
    private List<String> facilities;
    private List<String> images;
    private BigDecimal hourlyFee;
    private VenueStatus status;
    private LocalTime openTime;
    private LocalTime closeTime;
    private String contactName;
    private String contactPhone;
    private Double usageRate;
}
