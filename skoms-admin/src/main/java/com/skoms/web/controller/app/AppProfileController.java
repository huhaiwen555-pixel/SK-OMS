package com.skoms.web.controller.app;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.skoms.common.annotation.Log;
import com.skoms.common.config.RuoYiConfig;
import com.skoms.common.core.controller.BaseController;
import com.skoms.common.core.domain.AjaxResult;
import com.skoms.common.core.domain.entity.SysUser;
import com.skoms.common.enums.BusinessType;
import com.skoms.common.utils.JwtUtils;
import com.skoms.common.utils.ServletUtils;
import com.skoms.common.utils.StringUtils;
import com.skoms.common.utils.file.FileUploadUtils;
import com.skoms.common.utils.file.FileUtils;
import com.skoms.common.utils.file.MimeTypeUtils;
import com.skoms.framework.shiro.service.SysPasswordService;
import com.skoms.system.service.ISysUserService;

/**
 * 移动端个人信息控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/app/system/user")
public class AppProfileController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(AppProfileController.class);

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPasswordService passwordService;

    /**
     * 获取当前用户信息
     */
    private SysUser getCurrentUser()
    {
        String token = ServletUtils.getRequest().getHeader("Authorization");
        if (StringUtils.isEmpty(token))
        {
            return null;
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
            return null;
        }

        // 查询用户信息
        return userService.selectUserByLoginName(username);
    }

    /**
     * 查询用户个人信息
     */
    @GetMapping("/profile")
    public AjaxResult profile()
    {
        SysUser user = getCurrentUser();
        if (user == null)
        {
            return error("未登录或登录已过期");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roleGroup", userService.selectUserRoleGroup(user.getUserId()));
        result.put("postGroup", userService.selectUserPostGroup(user.getUserId()));

        return AjaxResult.success(result);
    }

    /**
     * 修改用户个人信息
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/profile")
    public AjaxResult updateProfile(@RequestBody SysUser user)
    {
        SysUser currentUser = getCurrentUser();
        if (currentUser == null)
        {
            return error("未登录或登录已过期");
        }

        currentUser.setUserName(user.getUserName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setSex(user.getSex());

        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser))
        {
            return error("修改用户'" + currentUser.getLoginName() + "'失败，手机号码已存在");
        }
        else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser))
        {
            return error("修改用户'" + currentUser.getLoginName() + "'失败，邮箱账号已存在");
        }

        if (userService.updateUserInfo(currentUser) > 0)
        {
            return success();
        }
        return error();
    }

    /**
     * 修改用户密码
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/profile/updatePwd")
    public AjaxResult updatePwd(@RequestBody Map<String, String> params)
    {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        SysUser user = getCurrentUser();
        if (user == null)
        {
            return error("未登录或登录已过期");
        }

        if (StringUtils.isEmpty(oldPassword))
        {
            return error("旧密码不能为空");
        }

        if (StringUtils.isEmpty(newPassword))
        {
            return error("新密码不能为空");
        }

        if (!passwordService.matches(user, oldPassword))
        {
            return error("修改密码失败，旧密码错误");
        }

        if (passwordService.matches(user, newPassword))
        {
            return error("新密码不能与旧密码相同");
        }

        user.setPassword(passwordService.encryptPassword(user.getLoginName(), newPassword, user.getSalt()));
        if (userService.resetUserPwd(user) > 0)
        {
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 上传用户头像
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/profile/avatar")
    public AjaxResult avatar(@RequestParam("file") MultipartFile file)
    {
        try
        {
            if (file.isEmpty())
            {
                return error("上传文件不能为空");
            }

            SysUser currentUser = getCurrentUser();
            if (currentUser == null)
            {
                return error("未登录或登录已过期");
            }

            String avatar = FileUploadUtils.upload(RuoYiConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION, true);
            if (userService.updateUserAvatar(currentUser.getUserId(), avatar))
            {
                String oldAvatar = currentUser.getAvatar();
                if (StringUtils.isNotEmpty(oldAvatar))
                {
                    FileUtils.deleteFile(RuoYiConfig.getProfile() + FileUtils.stripPrefix(oldAvatar));
                }

                Map<String, Object> result = new HashMap<>();
                result.put("imgUrl", avatar);
                return AjaxResult.success("上传成功", result);
            }
            return error("上传失败");
        }
        catch (Exception e)
        {
            log.error("上传头像失败！", e);
            return error(e.getMessage());
        }
    }
}
