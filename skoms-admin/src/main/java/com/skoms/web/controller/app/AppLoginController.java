package com.skoms.web.controller.app;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.skoms.common.constant.Constants;
import com.skoms.common.constant.UserConstants;
import com.skoms.common.core.controller.BaseController;
import com.skoms.common.core.domain.AjaxResult;
import com.skoms.common.core.domain.entity.SysMenu;
import com.skoms.common.core.domain.entity.SysRole;
import com.skoms.common.core.domain.entity.SysUser;
import com.skoms.common.enums.UserStatus;
import com.skoms.common.exception.user.UserBlockedException;
import com.skoms.common.exception.user.UserDeleteException;
import com.skoms.common.exception.user.UserNotExistsException;
import com.skoms.common.exception.user.UserPasswordNotMatchException;
import com.skoms.common.utils.DateUtils;
import com.skoms.common.utils.IpUtils;
import com.skoms.common.utils.JwtUtils;
import com.skoms.common.utils.MessageUtils;
import com.skoms.common.utils.ServletUtils;
import com.skoms.common.utils.StringUtils;
import com.skoms.framework.manager.AsyncManager;
import com.skoms.framework.manager.factory.AsyncFactory;
import com.skoms.framework.shiro.service.SysPasswordService;
import com.skoms.system.service.ISysConfigService;
import com.skoms.system.service.ISysMenuService;
import com.skoms.system.service.ISysUserService;

/**
 * 移动端登录控制器
 *
 * @author ruoyi
 */
@RestController
public class AppLoginController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private SysPasswordService passwordService;

    /**
     * 移动端登录
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody Map<String, String> params)
    {
        String username = params.get("username");
        String password = params.get("password");
        String code = params.get("code");
        String uuid = params.get("uuid");

        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
            return error("用户名或密码不能为空");
        }

        // 密码如果不在指定范围内 错误
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            return error("用户密码不在指定范围");
        }

        // 用户名不在指定范围内 错误
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            return error("用户名不在指定范围");
        }

        // 查询用户信息
        SysUser user = userService.selectUserByLoginName(username);

        if (user == null)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.not.exists")));
            return error("用户不存在");
        }

        if (UserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.delete")));
            return error("用户已被删除");
        }

        if (UserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.blocked")));
            return error("用户已被停用");
        }

        // 验证密码
        try
        {
            passwordService.validate(user, password);
        }
        catch (Exception e)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
            return error("用户名或密码错误");
        }

        // 记录登录信息
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        userService.updateLoginInfo(user.getUserId(), IpUtils.getIpAddr(ServletUtils.getRequest()), DateUtils.getNowDate());

        // 生成JWT令牌
        String token = JwtUtils.createJwt(username);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);

        return AjaxResult.success(result);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/getInfo")
    public AjaxResult getInfo()
    {
        String token = ServletUtils.getRequest().getHeader("Authorization");
        if (StringUtils.isEmpty(token))
        {
            return error("未登录或登录已过期");
        }

        // 去掉Bearer前缀
        if (token.startsWith("Bearer "))
        {
            token = token.substring(7);
        }

        // 从token中获取用户名
        String username = JwtUtils.getUsernameFromJwt(token);
        if (StringUtils.isEmpty(username))
        {
            return error("令牌无效");
        }

        // 查询用户信息
        SysUser user = userService.selectUserByLoginName(username);
        if (user == null)
        {
            return error("用户不存在");
        }

        // 设置角色权限
        setRolePermission(user);

        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roles", user.getRoles());
        result.put("permissions", getMenuPermission(user));

        return AjaxResult.success(result);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public AjaxResult logout()
    {
        return AjaxResult.success("退出成功");
    }

    /**
     * 获取验证码
     */
    @GetMapping("/captchaImage")
    public AjaxResult captchaImage()
    {
        Map<String, Object> result = new HashMap<>();
        result.put("captchaEnabled", false);
        result.put("img", "");
        result.put("uuid", StringUtils.getUUID());
        return AjaxResult.success(result);
    }

    /**
     * 设置角色权限
     *
     * @param user 用户信息
     */
    private void setRolePermission(SysUser user)
    {
        List<SysRole> roles = user.getRoles();
        if (!roles.isEmpty())
        {
            for (SysRole role : roles)
            {
                if (StringUtils.equals(role.getStatus(), UserConstants.ROLE_NORMAL) && !role.isAdmin())
                {
                    Set<String> rolePerms = menuService.selectPermsByRoleId(role.getRoleId());
                    role.setPermissions(rolePerms);
                }
            }
        }
    }

    /**
     * 获取菜单权限
     *
     * @param user 用户信息
     * @return 权限集合
     */
    private Set<String> getMenuPermission(SysUser user)
    {
        Set<String> perms = null;
        if (user.isAdmin())
        {
            perms = menuService.selectPermsByUserId(1L);
        }
        else
        {
            perms = menuService.selectPermsByUserId(user.getUserId());
        }
        return perms;
    }
}
