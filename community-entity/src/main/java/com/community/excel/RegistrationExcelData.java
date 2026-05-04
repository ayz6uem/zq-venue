package com.community.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationExcelData {

    @ExcelProperty("序号")
    @ColumnWidth(10)
    private Integer index;

    @ExcelProperty("姓名")
    @ColumnWidth(15)
    private String name;

    @ExcelProperty("联系电话")
    @ColumnWidth(15)
    private String phone;

    @ExcelProperty("楼栋单元")
    @ColumnWidth(20)
    private String buildingUnit;

    @ExcelProperty("参加人数")
    @ColumnWidth(12)
    private Integer participants;

    @ExcelProperty("报名状态")
    @ColumnWidth(12)
    private String status;

    @ExcelProperty("报名时间")
    @ColumnWidth(20)
    private String registeredAt;

    @ExcelProperty("签到时间")
    @ColumnWidth(20)
    private String checkInAt;
}
