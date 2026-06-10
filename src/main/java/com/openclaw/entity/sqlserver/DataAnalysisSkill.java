package com.openclaw.entity.sqlserver;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataAnalysisSkill {
    @JsonIgnore private int ID;
    @JsonIgnore private String matcodetype;
    @JsonIgnore private String vndcode;
    @JsonIgnore private String vndname;
    @JsonIgnore private String supplytype;
    @JsonIgnore private String matcode;
    @JsonIgnore private String matname;
    @JsonIgnore private BigDecimal sumdigit;
    @JsonIgnore private BigDecimal sumbasedigit;
    @JsonIgnore private BigDecimal stockbasedigit;
    @JsonIgnore private BigDecimal stock;
    @JsonIgnore private BigDecimal qldigit_hz;
    @JsonIgnore private BigDecimal qlbasedigit_hz;
    @JsonIgnore private LocalDateTime date8;
    @JsonIgnore private LocalDateTime arrivedate;
    @JsonIgnore private BigDecimal arrivedigit;
    @JsonIgnore private String progress;
    @JsonIgnore private String alertlevel;
    @JsonIgnore private String followpserson;
    @JsonIgnore private String remarks;
    @JsonIgnore private LocalDateTime alertdate;
    @JsonIgnore private LocalDateTime createtime;
    @JsonIgnore private String modifyname;
    @JsonIgnore private LocalDateTime modifydate;
    @JsonIgnore private String remarks1;
    @JsonIgnore private LocalDateTime chtime;
    @JsonIgnore private LocalDateTime finishtime;
    @JsonIgnore private int lockflag;
    @JsonIgnore private int ismodifyflag;

    private String 物料类别;
    private String 供应商编码;
    private String 供应商名称;
    private String 采购;
    private String 物料编码;
    private String 物料名称;
    private BigDecimal 需求量_基本量;
    private BigDecimal 需求量_业务量;
    private BigDecimal 库存量_业务量;
    private BigDecimal 库存量_基本量;
    private BigDecimal 总缺料量_基本量;
    private BigDecimal 总缺料量_业务量;
    private String 采购备注;
    private LocalDateTime 订单交期;
    private LocalDateTime 到货日期;
    private BigDecimal 到货数量;
    private String 过程确认;
    private String 预警等级;
    private String 跟踪人;
    private String 备注;
    private LocalDateTime 预警日期;
    private LocalDateTime 推送日期;
    private int 是否完成;
    private LocalDateTime 完成时间;


    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getMatcodetype() {
        return matcodetype;
    }

    public void setMatcodetype(String matcodetype) {
        this.matcodetype = matcodetype;
    }

    public String getVndcode() {
        return vndcode;
    }

    public void setVndcode(String vndcode) {
        this.vndcode = vndcode;
    }

    public String getVndname() {
        return vndname;
    }

    public void setVndname(String vndname) {
        this.vndname = vndname;
    }

    public String getSupplytype() {
        return supplytype;
    }

    public void setSupplytype(String supplytype) {
        this.supplytype = supplytype;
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

    public BigDecimal getSumdigit() {
        return sumdigit;
    }

    public void setSumdigit(BigDecimal sumdigit) {
        this.sumdigit = sumdigit;
    }

    public BigDecimal getSumbasedigit() {
        return sumbasedigit;
    }

    public void setSumbasedigit(BigDecimal sumbasedigit) {
        this.sumbasedigit = sumbasedigit;
    }

    public BigDecimal getStockbasedigit() {
        return stockbasedigit;
    }

    public void setStockbasedigit(BigDecimal stockbasedigit) {
        this.stockbasedigit = stockbasedigit;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public void setStock(BigDecimal stock) {
        this.stock = stock;
    }

    public BigDecimal getQldigit_hz() {
        return qldigit_hz;
    }

    public void setQldigit_hz(BigDecimal qldigit_hz) {
        this.qldigit_hz = qldigit_hz;
    }

    public BigDecimal getQlbasedigit_hz() {
        return qlbasedigit_hz;
    }

    public void setQlbasedigit_hz(BigDecimal qlbasedigit_hz) {
        this.qlbasedigit_hz = qlbasedigit_hz;
    }

    public LocalDateTime getDate8() {
        return date8;
    }

    public void setDate8(LocalDateTime date8) {
        this.date8 = date8;
    }

    public LocalDateTime getArrivedate() {
        return arrivedate;
    }

    public void setArrivedate(LocalDateTime arrivedate) {
        this.arrivedate = arrivedate;
    }

    public BigDecimal getArrivedigit() {
        return arrivedigit;
    }

    public void setArrivedigit(BigDecimal arrivedigit) {
        this.arrivedigit = arrivedigit;
    }

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    public String getAlertlevel() {
        return alertlevel;
    }

    public void setAlertlevel(String alertlevel) {
        this.alertlevel = alertlevel;
    }

    public String getFollowpserson() {
        return followpserson;
    }

    public void setFollowpserson(String followpserson) {
        this.followpserson = followpserson;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getAlertdate() {
        return alertdate;
    }

    public void setAlertdate(LocalDateTime alertdate) {
        this.alertdate = alertdate;
    }

    public LocalDateTime getCreatetime() {
        return createtime;
    }

    public void setCreatetime(LocalDateTime createtime) {
        this.createtime = createtime;
    }

    public String getModifyname() {
        return modifyname;
    }

    public void setModifyname(String modifyname) {
        this.modifyname = modifyname;
    }

    public LocalDateTime getModifydate() {
        return modifydate;
    }

    public void setModifydate(LocalDateTime modifydate) {
        this.modifydate = modifydate;
    }

    public String getRemarks1() {
        return remarks1;
    }

    public void setRemarks1(String remarks1) {
        this.remarks1 = remarks1;
    }

    public LocalDateTime getChtime() {
        return chtime;
    }

    public void setChtime(LocalDateTime chtime) {
        this.chtime = chtime;
    }

    public LocalDateTime getFinishtime() {
        return finishtime;
    }

    public void setFinishtime(LocalDateTime finishtime) {
        this.finishtime = finishtime;
    }

    public int getLockflag() {
        return lockflag;
    }

    public void setLockflag(int lockflag) {
        this.lockflag = lockflag;
    }

    public int getIsmodifyflag() {
        return ismodifyflag;
    }

    public void setIsmodifyflag(int ismodifyflag) {
        this.ismodifyflag = ismodifyflag;
    }

    public String get物料类别() {
        return 物料类别;
    }

    public void set物料类别(String 物料类别) {
        this.物料类别 = 物料类别;
    }

    public String get供应商编码() {
        return 供应商编码;
    }

    public void set供应商编码(String 供应商编码) {
        this.供应商编码 = 供应商编码;
    }

    public String get供应商名称() {
        return 供应商名称;
    }

    public void set供应商名称(String 供应商名称) {
        this.供应商名称 = 供应商名称;
    }

    public String get采购() {
        return 采购;
    }

    public void set采购(String 采购) {
        this.采购 = 采购;
    }

    public String get物料编码() {
        return 物料编码;
    }

    public void set物料编码(String 物料编码) {
        this.物料编码 = 物料编码;
    }

    public String get物料名称() {
        return 物料名称;
    }

    public void set物料名称(String 物料名称) {
        this.物料名称 = 物料名称;
    }

    public BigDecimal get需求量_基本量() {
        return 需求量_基本量;
    }

    public void set需求量_基本量(BigDecimal 需求量_基本量) {
        this.需求量_基本量 = 需求量_基本量;
    }

    public BigDecimal get需求量_业务量() {
        return 需求量_业务量;
    }

    public void set需求量_业务量(BigDecimal 需求量_业务量) {
        this.需求量_业务量 = 需求量_业务量;
    }

    public BigDecimal get库存量_业务量() {
        return 库存量_业务量;
    }

    public void set库存量_业务量(BigDecimal 库存量_业务量) {
        this.库存量_业务量 = 库存量_业务量;
    }

    public BigDecimal get库存量_基本量() {
        return 库存量_基本量;
    }

    public void set库存量_基本量(BigDecimal 库存量_基本量) {
        this.库存量_基本量 = 库存量_基本量;
    }

    public BigDecimal get总缺料量_基本量() {
        return 总缺料量_基本量;
    }

    public void set总缺料量_基本量(BigDecimal 总缺料量_基本量) {
        this.总缺料量_基本量 = 总缺料量_基本量;
    }

    public BigDecimal get总缺料量_业务量() {
        return 总缺料量_业务量;
    }

    public void set总缺料量_业务量(BigDecimal 总缺料量_业务量) {
        this.总缺料量_业务量 = 总缺料量_业务量;
    }

    public String get采购备注() {
        return 采购备注;
    }

    public void set采购备注(String 采购备注) {
        this.采购备注 = 采购备注;
    }

    public LocalDateTime get订单交期() {
        return 订单交期;
    }

    public void set订单交期(LocalDateTime 订单交期) {
        this.订单交期 = 订单交期;
    }

    public LocalDateTime get到货日期() {
        return 到货日期;
    }

    public void set到货日期(LocalDateTime 到货日期) {
        this.到货日期 = 到货日期;
    }

    public BigDecimal get到货数量() {
        return 到货数量;
    }

    public void set到货数量(BigDecimal 到货数量) {
        this.到货数量 = 到货数量;
    }

    public String get过程确认() {
        return 过程确认;
    }

    public void set过程确认(String 过程确认) {
        this.过程确认 = 过程确认;
    }

    public String get预警等级() {
        return 预警等级;
    }

    public void set预警等级(String 预警等级) {
        this.预警等级 = 预警等级;
    }

    public String get跟踪人() {
        return 跟踪人;
    }

    public void set跟踪人(String 跟踪人) {
        this.跟踪人 = 跟踪人;
    }

    public String get备注() {
        return 备注;
    }

    public void set备注(String 备注) {
        this.备注 = 备注;
    }

    public LocalDateTime get预警日期() {
        return 预警日期;
    }

    public void set预警日期(LocalDateTime 预警日期) {
        this.预警日期 = 预警日期;
    }

    public LocalDateTime get推送日期() {
        return 推送日期;
    }

    public void set推送日期(LocalDateTime 推送日期) {
        this.推送日期 = 推送日期;
    }

    public int get是否完成() {
        return 是否完成;
    }

    public void set是否完成(int 是否完成) {
        this.是否完成 = 是否完成;
    }

    public LocalDateTime get完成时间() {
        return 完成时间;
    }

    public void set完成时间(LocalDateTime 完成时间) {
        this.完成时间 = 完成时间;
    }
}
