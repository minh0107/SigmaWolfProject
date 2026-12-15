/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;
import java.sql.SQLException;
/**
 *
 * @author Vu Duc Hai
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private static final int DUPLICATE_KEY = 2627;
    private static final int DUPLICATE_INDEX = 2601;
    private static final int FOREIGN_KEY = 547;

    private final int sqlErrorCode;

    public DataAccessException(String message, SQLException cause) {
        super(message, cause);
        this.sqlErrorCode = cause == null ? 0 : cause.getErrorCode();
    }

    /** Vi phạm UNIQUE constraint / unique index (ví dụ trùng email). */
    public boolean isDuplicateKey() {
        return sqlErrorCode == DUPLICATE_KEY || sqlErrorCode == DUPLICATE_INDEX;
    }

    /** Vi phạm FOREIGN KEY (xóa bản ghi đang được tham chiếu). */
    public boolean isForeignKeyViolation() {
        return sqlErrorCode == FOREIGN_KEY;
    }
}
