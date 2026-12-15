/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Phan biet tieu de, thong so cua san pham
 */

import model.SpecificationGroup;
import model.SpecificationRow;

import java.util.ArrayList;
import java.util.List;

public class SpecificationParser {

    public static List<SpecificationGroup> parse(String description) {

        List<SpecificationGroup> groups = new ArrayList<>();

        if (description == null || description.trim().isEmpty()) {
            return groups;
        }

        String[] lines = description.split("\\r?\\n");

        SpecificationGroup currentGroup = null;

        boolean previousLineBlank = true;

        for (String rawLine : lines) {

            String line = rawLine.trim();

            // Bo qua dong trong
            if (line.isEmpty()) {
                previousLineBlank = true;
                continue;
            }

            // Phan biet tieu de nhom
            boolean hasColon = line.contains(":");

            if (!hasColon && previousLineBlank) {

                currentGroup = new SpecificationGroup(line);

                groups.add(currentGroup);

            } else {

                // Neu chua co nhom thi tao nhom mac dinh
                if (currentGroup == null) {

                    currentGroup = new SpecificationGroup(
                        "Thông tin cơ bản"
                    );

                    groups.add(currentGroup);
                }

                if (hasColon) {

                    // Tach ten thong so va gia tri
                    int separator = line.indexOf(':');

                    String name = line.substring(
                        0, separator
                    ).trim();

                    String value = line.substring(
                        separator + 1
                    ).trim();

                    currentGroup.addRow(
                        new SpecificationRow(
                            name,
                            value,
                            false
                        )
                    );

                } else {

                    // Dong tinh nang khong co dau hai cham
                    currentGroup.addRow(
                        new SpecificationRow(
                            line,
                            "",
                            true
                        )
                    );
                }
            }

            previousLineBlank = false;
        }

        // Loai bo cac nhom rong
        groups.removeIf(group ->
            group.getRows().isEmpty()
        );

        return groups;
    }
}
