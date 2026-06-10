package com.openclaw.entity.oracle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OracleSkill {
    private String id;
    private String banzu;
    private String gwname;
    private String gwnumber;
    private String gwlevel;
    private String fgwname;
    private String fgwnumber;
    private String fgwlevel;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBanzu() {
        return banzu;
    }

    public void setBanzu(String banzu) {
        this.banzu = banzu;
    }

    public String getGwname() {
        return gwname;
    }

    public void setGwname(String gwname) {
        this.gwname = gwname;
    }

    public String getGwnumber() {
        return gwnumber;
    }

    public void setGwnumber(String gwnumber) {
        this.gwnumber = gwnumber;
    }

    public String getGwlevel() {
        return gwlevel;
    }

    public void setGwlevel(String gwlevel) {
        this.gwlevel = gwlevel;
    }

    public String getFgwname() {
        return fgwname;
    }

    public void setFgwname(String fgwname) {
        this.fgwname = fgwname;
    }

    public String getFgwnumber() {
        return fgwnumber;
    }

    public void setFgwnumber(String fgwnumber) {
        this.fgwnumber = fgwnumber;
    }

    public String getFgwlevel() {
        return fgwlevel;
    }

    public void setFgwlevel(String fgwlevel) {
        this.fgwlevel = fgwlevel;
    }
}
