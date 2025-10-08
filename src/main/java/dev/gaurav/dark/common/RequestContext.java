package dev.gaurav.dark.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class RequestContext {
    public HttpServletRequest getRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            return attrs.getRequest();
        }
        throw new IllegalStateException("No current HTTP request found");
    }

    public String getHeader(String headerName) {
        return getRequest().getHeader(headerName);
    }

    public String getUserAgent() {
        return getHeader("User-Agent");
    }

    public String getClientIp() {
        return this.getRequest().getRemoteAddr();
    }
}
