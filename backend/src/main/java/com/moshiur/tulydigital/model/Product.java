package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.ProductId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;


import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product")
@IdClass(ProductId.class) // Link to the composite key class
public class Product extends BaseEntity {

    @Id
    @Column(name = "zid", nullable = false)
    private int zid;

    @Id
    @Column(name = "xitem", nullable = false)
    private String xitem;

    @Column(name = "xdesc")
    private String xdesc;

    @Column(name = "xunit")
    private String xunit;

    @Column(name = "xunitpur")
    private String xunitpur;

    @Column(name = "xcfpur")
    private BigDecimal xcfpur;

    @Column(name = "xunitsel")
    private String xunitsel;

    @Column(name = "xcfsel")
    private BigDecimal xcfsel;

    @Column(name = "xminqty")
    private BigDecimal xminqty;

    @Column(name = "xmaxqty")
    private BigDecimal xmaxqty;

    @Column(name = "xgitem")
    private String xgitem;

    @Column(name = "xcatitem")
    private String xcatitem;



    @Column(name = "xtitem")
    private String xtitem;


    @Column(name = "zactive")
    private String zactive;

    @Column(name = "xrate")
    private BigDecimal xrate;

    @Column(name = "xprodnature")
    private String xprodnature;
    @Column(name = "xgenericname")
    private String xgenericname;
    @Column(name = "xgenericdesc")
    private String xgenericdesc;
    @Column(name = "xdrugtype")
    private String xdrugtype;
    @Column(name = "xstrength")
    private  String xstrength;
    @Column(name = "xroute")
    private String xroute;
    @Column(name = "xbatmg")
    private String xbatmg;
    @Column(name = "xreordqty")
    private Double xreordqty;

    public int getZid() {
        return zid;
    }

    public void setZid(int zid) {
        this.zid = zid;
    }

    public String getXitem() {
        return xitem;
    }

    public void setXitem(String xitem) {
        this.xitem = xitem;
    }

    public String getXdesc() {
        return xdesc;
    }

    public void setXdesc(String xdesc) {
        this.xdesc = xdesc;
    }

    public String getXunit() {
        return xunit;
    }

    public void setXunit(String xunit) {
        this.xunit = xunit;
    }

    public String getXunitpur() {
        return xunitpur;
    }

    public void setXunitpur(String xunitpur) {
        this.xunitpur = xunitpur;
    }

    public BigDecimal getXcfpur() {
        return xcfpur;
    }

    public void setXcfpur(BigDecimal xcfpur) {
        this.xcfpur = xcfpur;
    }

    public String getXunitsel() {
        return xunitsel;
    }

    public void setXunitsel(String xunitsel) {
        this.xunitsel = xunitsel;
    }

    public BigDecimal getXcfsel() {
        return xcfsel;
    }

    public void setXcfsel(BigDecimal xcfsel) {
        this.xcfsel = xcfsel;
    }

    public BigDecimal getXminqty() {
        return xminqty;
    }

    public void setXminqty(BigDecimal xminqty) {
        this.xminqty = xminqty;
    }

    public BigDecimal getXmaxqty() {
        return xmaxqty;
    }

    public void setXmaxqty(BigDecimal xmaxqty) {
        this.xmaxqty = xmaxqty;
    }

    public String getXgitem() {
        return xgitem;
    }

    public void setXgitem(String xgitem) {
        this.xgitem = xgitem;
    }

    public String getXcatitem() {
        return xcatitem;
    }

    public void setXcatitem(String xcatitem) {
        this.xcatitem = xcatitem;
    }

    public String getXtitem() {
        return xtitem;
    }

    public void setXtitem(String xtitem) {
        this.xtitem = xtitem;
    }

    public String getZactive() {
        return zactive;
    }

    public void setZactive(String zactive) {
        this.zactive = zactive;
    }

    public BigDecimal getXrate() {
        return xrate;
    }

    public void setXrate(BigDecimal xrate) {
        this.xrate = xrate;
    }

    public String getXprodnature() {
        return xprodnature;
    }

    public void setXprodnature(String xprodnature) {
        this.xprodnature = xprodnature;
    }

    public String getXgenericname() {
        return xgenericname;
    }

    public void setXgenericname(String xgenericname) {
        this.xgenericname = xgenericname;
    }

    public String getXgenericdesc() {
        return xgenericdesc;
    }

    public void setXgenericdesc(String xgenericdesc) {
        this.xgenericdesc = xgenericdesc;
    }

    public String getXdrugtype() {
        return xdrugtype;
    }

    public void setXdrugtype(String xdrugtype) {
        this.xdrugtype = xdrugtype;
    }

    public String getXstrength() {
        return xstrength;
    }

    public void setXstrength(String xstrength) {
        this.xstrength = xstrength;
    }

    public String getXroute() {
        return xroute;
    }

    public void setXroute(String xroute) {
        this.xroute = xroute;
    }

    public String getXbatmg() {
        return xbatmg;
    }

    public void setXbatmg(String xbatmg) {
        this.xbatmg = xbatmg;
    }

    public Double getXreordqty() {
        return xreordqty;
    }

    public void setXreordqty(Double xreordqty) {
        this.xreordqty = xreordqty;
    }
}
