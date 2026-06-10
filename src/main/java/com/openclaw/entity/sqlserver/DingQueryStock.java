package com.openclaw.entity.sqlserver;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DingQueryStock {
    @JsonProperty("编码")
    private String stCode;
    private String matcode;
    private String matname;
    @JsonProperty("物料编码")
    private String matCode;
    @JsonProperty("物料名称")
    private String matName;
    @JsonProperty("物料库存")
    private double unLimitStock;
    @JsonProperty("物料储位")
    private String location;

    public String getStCode() {
        return stCode;
    }

    public void setStCode(String stCode) {
        this.stCode = stCode;
    }

    public String getMatCode() {
        return matCode;
    }

    public String getMatcode() {
        return matcode;
    }

    public void setMatcode(String matcode) {
        this.matcode = matcode;
    }

    public String getMatname() {
        return matname;
    }

    public void setMatname(String matname) {
        this.matname = matname;
    }

    public void setMatCode(String matCode) {
        this.matCode = matCode;
    }

    public String getMatName() {
        return matName;
    }

    public void setMatName(String matName) {
        this.matName = matName;
    }

    public double getUnLimitStock() {
        return unLimitStock;
    }

    public void setUnLimitStock(double unLimitStock) {
        this.unLimitStock = unLimitStock;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
