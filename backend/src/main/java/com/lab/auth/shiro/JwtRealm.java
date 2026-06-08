package com.lab.auth.shiro;

import com.lab.auth.entity.SysUser;
import com.lab.auth.mapper.SysUserMapper;
import com.lab.auth.util.JwtUtil;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 自定义Realm，处理JWT认证和授权
 */
@Component
public class JwtRealm extends AuthorizingRealm {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 必须重写此方法，否则Shiro不会使用我们的Token
     */
    @Override
    public boolean supports(AuthenticationToken token) {
        return token instanceof JwtToken;
    }

    /**
     * 认证 - 验证JWT令牌
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {
        JwtToken jwtToken = (JwtToken) authenticationToken;
        String token = jwtToken.getToken();

        // 验证令牌
        if (!jwtUtil.verifyToken(token)) {
            throw new AuthenticationException("令牌无效或已过期");
        }

        // 获取用户名
        String username = jwtUtil.getUsername(token);
        if (username == null) {
            throw new AuthenticationException("令牌解析失败");
        }

        // 查询用户
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UnknownAccountException("用户不存在");
        }

        if (user.getStatus() == 0) {
            throw new LockedAccountException("账户已被禁用");
        }

        return new SimpleAuthenticationInfo(user, token, getName());
    }

    /**
     * 授权 - 获取用户角色和权限
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        SysUser user = (SysUser) principals.getPrimaryPrincipal();

        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();

        // 获取用户角色
        List<String> roles = userMapper.findRolesByUserId(user.getId());
        Set<String> roleSet = new HashSet<>(roles);
        authorizationInfo.setRoles(roleSet);

        // 获取用户权限
        List<String> permissions = userMapper.findPermissionsByUserId(user.getId());
        Set<String> permissionSet = new HashSet<>(permissions);
        authorizationInfo.setStringPermissions(permissionSet);

        return authorizationInfo;
    }
}
