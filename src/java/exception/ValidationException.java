/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Vu Duc Hai
 */
public class ValidationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super(summary(errors), 400);
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<String, String>(errors));
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    private static String summary(Map<String, String> errors) {
        StringBuilder sb = new StringBuilder();
        for (String m : errors.values()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(m);
        }
        return sb.length() == 0 ? "Dữ liệu không hợp lệ" : sb.toString();
    }
}
