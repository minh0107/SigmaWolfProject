/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.Map;
import java.util.regex.Pattern;

/**
 *
 * @author Vu Duc Hai
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    /** Số điện thoại VN: 0xxxxxxxxx hoặc +84xxxxxxxxx (10 chữ số sau khi bỏ mã). */
    private static final Pattern PHONE = Pattern.compile("^(\\+84|0)\\d{9}$");

    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 128;

    private Validator() {
    }

    /** Cắt khoảng trắng hai đầu, bỏ ký tự điều khiển (xuống dòng, tab...). null thành chuỗi rỗng. */
    public static String clean(String s) {
        if (s == null) {
            return "";
        }
        return s.replaceAll("\\p{Cntrl}", "").trim();
    }

    public static String normalizeEmail(String s) {
        return clean(s).toLowerCase();
    }

    public static void fullName(Map<String, String> errors, String key, String v) {
        text(errors, key, "Họ tên", v, 100, true);
    }

    public static void email(Map<String, String> errors, String key, String v) {
        if (v.isEmpty()) {
            errors.put(key, "Vui lòng nhập email");
        } else if (v.length() > 255 || !EMAIL.matcher(v).matches()) {
            errors.put(key, "Email không hợp lệ");
        }
    }

    public static void phone(Map<String, String> errors, String key, String v, boolean required) {
        if (v.isEmpty()) {
            if (required) {
                errors.put(key, "Vui lòng nhập số điện thoại");
            }
        } else if (!PHONE.matcher(v).matches()) {
            errors.put(key, "Số điện thoại không hợp lệ (ví dụ 0901234567)");
        }
    }

    /** Mật khẩu: 8-128 ký tự, có ít nhất một chữ cái và một chữ số. Không trim vì khoảng trắng là hợp lệ. */
    public static void password(Map<String, String> errors, String key, String v) {
        if (v == null || v.isEmpty()) {
            errors.put(key, "Vui lòng nhập mật khẩu");
        } else if (v.length() < PASSWORD_MIN || v.length() > PASSWORD_MAX) {
            errors.put(key, "Mật khẩu phải từ " + PASSWORD_MIN + " đến " + PASSWORD_MAX + " ký tự");
        } else if (!containsLetter(v) || !containsDigit(v)) {
            errors.put(key, "Mật khẩu phải có cả chữ cái và chữ số");
        }
    }

    public static void text(Map<String, String> errors, String key, String label, String v, int max, boolean required) {
        if (v.isEmpty()) {
            if (required) {
                errors.put(key, "Vui lòng nhập " + label.toLowerCase());
            }
        } else if (v.length() > max) {
            errors.put(key, label + " tối đa " + max + " ký tự");
        }
    }

    private static boolean containsLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetter(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsDigit(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /** Thoát ký tự đặc biệt của LIKE trong SQL Server (% _ [) để tìm kiếm theo đúng nghĩa đen. */
    public static String likeEscape(String s) {
        return s.replace("[", "[[]").replace("%", "[%]").replace("_", "[_]");
    }
}
