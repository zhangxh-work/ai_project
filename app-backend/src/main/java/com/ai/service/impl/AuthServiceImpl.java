package com.ai.service.impl;

import com.ai.common.JwtUtil;
import com.ai.dto.LoginRequest;
import com.ai.dto.RegisterRequest;
import com.ai.dto.UserResponse;
import com.ai.entity.LoginLog;
import com.ai.entity.User;
import com.ai.mapper.UserMapper;
import com.ai.service.AuthService;
import com.ai.service.LoginLogService;
import com.ai.service.UserService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private static final String ONLINE_USER_KEY_PREFIX = "online:user:";

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LoginLogService loginLogService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.remember-expiration}")
    private long rememberExpiration;

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userService.existsByAccount(request.getAccount())) {
            throw new RuntimeException("账号已存在");
        }

        if (userService.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        if (userService.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }

        User user = new User();
        user.setAccount(request.getAccount());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setIsDeleted(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userMapper.insert(user);

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        return response;
    }

    @Override
    public String login(LoginRequest request) {
        HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String ip = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getAccount(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String username = request.getAccount();
            boolean remember = request.getRemember() != null && request.getRemember();
            String token = jwtUtil.generateTokenWithRemember(username, remember);

            try {
                long expirationTime = remember ? rememberExpiration : jwtExpiration;
                String onlineKey = ONLINE_USER_KEY_PREFIX + username;
                redisTemplate.opsForValue().set(onlineKey, username, expirationTime, TimeUnit.MILLISECONDS);
            } catch (Exception redisException) {
                log.warn("Redis操作失败，不影响登录: {}", redisException.getMessage());
            }

            recordLoginLog(username, ip, userAgent, "成功", "登录成功");

            return token;
        } catch (Exception e) {
            recordLoginLog(request.getAccount(), ip, userAgent, "失败", "用户名或密码错误");
            throw new RuntimeException("用户名或密码错误");
        }
    }

    private void recordLoginLog(String username, String ip, String userAgent, String status, String msg) {
        LoginLog loginLog = new LoginLog();
        loginLog.setUsername(username);
        loginLog.setIp(ip);
        loginLog.setBrowser(getBrowser(userAgent));
        loginLog.setOs(getOs(userAgent));
        loginLog.setStatus(status);
        loginLog.setMsg(msg);
        loginLog.setLoginTime(LocalDateTime.now());

        User user = userService.findByUsername(username);
        if (user != null) {
            loginLog.setUserId(user.getId());
        }

        loginLogService.save(loginLog);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String getBrowser(String userAgent) {
        if (userAgent.contains("Chrome")) {
            return "Chrome";
        } else if (userAgent.contains("Firefox")) {
            return "Firefox";
        } else if (userAgent.contains("Safari")) {
            return "Safari";
        } else if (userAgent.contains("Edge")) {
            return "Edge";
        } else if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
            return "IE";
        } else {
            return "Other";
        }
    }

    private String getOs(String userAgent) {
        if (userAgent.contains("Windows")) {
            return "Windows";
        } else if (userAgent.contains("Macintosh")) {
            return "MacOS";
        } else if (userAgent.contains("Linux")) {
            return "Linux";
        } else if (userAgent.contains("Android")) {
            return "Android";
        } else if (userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            return "iOS";
        } else {
            return "Other";
        }
    }

    @Override
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null) {
            String username = authentication.getPrincipal().toString();
            try {
                String onlineKey = ONLINE_USER_KEY_PREFIX + username;
                redisTemplate.delete(onlineKey);
            } catch (Exception redisException) {
                log.warn("Redis操作失败，不影响退出: {}", redisException.getMessage());
            }
        }
        SecurityContextHolder.clearContext();
    }
}