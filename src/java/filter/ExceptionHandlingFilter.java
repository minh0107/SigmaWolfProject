
package filter;

import exception.BusinessException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import util.RequestUtil;

/**
 *
 * @author Vu Duc Hai
 */
public class ExceptionHandlingFilter implements Filter{
    private ServletContext ctx;
    
    @Override
    public void init(FilterConfig cfg) {
        this.ctx = cfg.getServletContext();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain fc) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        
        try{
            fc.doFilter(req, res);
        } catch(IOException | ServletException | RuntimeException e){
            handle(unwrap(e) , request, response);
        }
    }
    
    private Throwable unwrap(Throwable t) {
        while (t instanceof ServletException && t.getCause() != null) t = t.getCause();
        return t;
    }
    
    private void handle(Throwable ex, HttpServletRequest req, HttpServletResponse res)
            throws IOException, ServletException {
        int status;
        String message;

        if (ex instanceof BusinessException) {
            status = ((BusinessException) ex).getStatus();
            message = ex.getMessage();
        } else if (ex instanceof IllegalArgumentException) {
            status = 400;
            message = ex.getMessage();
        } else {
            status = 500;
            message = "Lỗi hệ thống";                       
            ctx.log("Unhandled exception tại " + req.getRequestURI(), ex);
        }

        if (res.isCommitted()) return;
        res.reset();
        res.setStatus(status);

        if (RequestUtil.isAcceptRequest(req)) {
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"status\":" + status
                    + ",\"message\":\"" + escape(message) + "\""
                    + ",\"path\":\"" + escape(req.getRequestURI()) + "\"}");
        } else {
            req.setAttribute("errorStatus", status);
            req.setAttribute("errorMessage", message);
            req.getRequestDispatcher("/error.jsp").forward(req, res);
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    @Override public void destroy() {}
    
    
}
