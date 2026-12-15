/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * This file to 
 * 
 * 
 * @author Vu Duc Hai
 * Last modify: 12/12/2026 
 */
public final class RequestUtil {
    private RequestUtil(){}
    
    public static boolean isAcceptRequest(HttpServletRequest req){
        String accept = req.getHeader("Accept");
        return req.getRequestURI().contains("/api/") 
                || (accept != null && accept.contains("application/json"))
                || "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
    }
    
    /**
     * Returns the complete servlet path, including additional path information
     * if available.
     *
     * @param req the HTTP request from the client
     * @return the servlet path combined with the path info, if available
     */
    public static String path(HttpServletRequest req) {
        String p = req.getServletPath();
        return req.getPathInfo() != null ? p + req.getPathInfo() : p;
    }
}
