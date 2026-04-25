package org.example.model;

import java.util.Map;

public class RefDataInfo {
    
    private String id;
    private String cusip;
    private String productType;
    private Long recTimeStamp;
    private Long lastUpdateTime;
    private Map<String, Object> data;
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getCusip() {
        return cusip;
    }
    
    public void setCusip(String cusip) {
        this.cusip = cusip;
    }
    
    public String getProductType() {
        return productType;
    }
    
    public void setProductType(String productType) {
        this.productType = productType;
    }
    
    public Long getRecTimeStamp() {
        return recTimeStamp;
    }
    
    public void setRecTimeStamp(Long recTimeStamp) {
        this.recTimeStamp = recTimeStamp;
    }
    
    public Long getLastUpdateTime() {
        return lastUpdateTime;
    }
    
    public void setLastUpdateTime(Long lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }
    
    public Map<String, Object> getData() {
        return data;
    }
    
    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}
