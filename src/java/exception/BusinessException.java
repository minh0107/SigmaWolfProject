/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;

/**
 *
 * @author Vu Duc Hai
 */
public class BusinessException extends RuntimeException{
    private final int status;
    public BusinessException(String message, int status){
        super(message);
        this.status = status;
    }
    public int getStatus(){
        return status;
    }
}
