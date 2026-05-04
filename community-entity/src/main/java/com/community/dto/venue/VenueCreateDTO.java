package com.community.dto.venue;

import com.community.common.enums.VenueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class VenueCreateDTO {

    @NotBlank(message = "场地名称不能为空")
    private String name;

    @NotNull(message = "场地类型不能为空")
    private VenueType type;

    private String location;

    @NotNull(message = "场地容量不能为空")
    private Integer capacity;

    private List<String> facilities;

    private List<String> images;

    @NotNull(message = "每小时费用不能为空")
    private BigDecimal hourlyFee;

    private LocalTime openTime;

    private LocalTime closeTime;

    private String contactName;

    private String contactPhone;
}
