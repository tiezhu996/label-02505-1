package com.lab.auth.shiro;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.auth.util.Result;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.web.filter.authc.AuthenticatingFilter;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMethod;

import java.io.IOException;

/**
 * JWT过滤器，交由Shiro标准过滤器链管理生命周期和ThreadContext清理。
 */
public class JwtFilter extends AuthenticatingFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    protected AuthenticationToken createToken(ServletRequest request, ServletResponse response) {
        String token = getToken((HttpServletRequest) request);
        if (StringUtils.hasText(token)) {
            return new JwtToken(token);
        }
        return null;
    }

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI();
        if (RequestMethod.OPTIONS.name().equals(httpRequest.getMethod())) {
            return true;
        }
        // 防御性放行：即使过滤器链配置变更，也不拦截登录/健康检查入口
        if (path.startsWith("/api/auth/") || path.startsWith("/actuator/") || "/error".equals(path)) {
            return true;
        }
        return false;
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        String token = getToken((HttpServletRequest) request);
        if (!StringUtils.hasText(token)) {
            responseUnauthorized(response, "请先登录");
            return false;
        }
        try {
            // 每次请求都执行认证，避免复用旧认证态。
            return executeLogin(request, response);
        } catch (AuthenticationException e) {
            responseUnauthorized(response, "令牌无效或已过期");
            return false;
        }
    }

    @Override
    protected boolean onLoginFailure(AuthenticationToken token, AuthenticationException e,
                                     ServletRequest request, ServletResponse response) {
        try {
            responseUnauthorized(response, "令牌无效或已过期");
        } catch (IOException ex) {
            // no-op
        }
        return false;
    }

    private String getToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    private void responseUnauthorized(ServletResponse response, String message) throws IOException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
        httpResponse.setContentType("application/json;charset=UTF-8");
        Result<Object> result = Result.unauthorized(message);
        ObjectMapper mapper = new ObjectMapper();
        httpResponse.getWriter().write(mapper.writeValueAsString(result));
    }
}
