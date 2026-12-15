/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Model dai dien cho 1 nhom thong so 
 */

import java.util.ArrayList;
import java.util.List;

public class SpecificationGroup {

    private String title;

    private List<SpecificationRow> rows;

    public SpecificationGroup() {
        rows = new ArrayList<>();
    }

    public SpecificationGroup(String title) {
        this.title = title;
        rows = new ArrayList<>();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<SpecificationRow> getRows() {
        return rows;
    }

    public void setRows(List<SpecificationRow> rows) {
        this.rows = rows;
    }

    public void addRow(SpecificationRow row) {
        rows.add(row);
    }
}
