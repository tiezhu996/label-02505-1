package com.lab.auth.shiro;

import org.apache.shiro.authc.AuthenticationToken;

/**
 * 自定义JWT Token，用于Shiro认证
 */
public class JwtToken implements AuthenticationToken {

    private final String token;

    public JwtToken(String token) {
        this.token = token;
    }

    @Override
    public Object getPrincipal() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    public String getToken() {
        return token;
    }
}
