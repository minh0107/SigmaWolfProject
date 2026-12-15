/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Model chi tiet thong so ky thuat 
 */


public class SpecificationRow {

    private String name;
    private String value;
    private boolean feature;

    public SpecificationRow() {
    }

    public SpecificationRow(
            String name,
            String value,
            boolean feature) {

        this.name = name;
        this.value = value;
        this.feature = feature;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isFeature() {
        return feature;
    }

    public void setFeature(boolean feature) {
        this.feature = feature;
    }
}
