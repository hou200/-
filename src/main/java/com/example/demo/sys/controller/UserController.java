package com.example.demo.sys.controller;

import com.example.demo.sys.entity.User;
import com.example.demo.sys.mapper.UserMapper;
import com.example.demo.sys.service.IUserService;
import com.example.demo.sys.common.Result;
import com.example.demo.utils.Md5Util;
import com.example.demo.utils.RedisUtil;
import com.example.demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/sys/user")
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    private IUserService userService;
 
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RedisUtil redisUtil;
    
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> request) {
        try {
            System.out.println("收到注册请求: " + request);
            
            // 支持两种参数格式
            String username = request.get("username") != null ? request.get("username") : request.get("userName");
            String password = request.get("password") != null ? request.get("password") : request.get("userPassword");
            String email = request.get("email") != null ? request.get("email") : request.get("userEmail");
            
            System.out.println("解析的参数 - username: " + username + ", password: " + password + ", email: " + email);
            
            // 参数验证
            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }
            if (email == null || email.trim().isEmpty()) {
                return Result.error("邮箱不能为空");
            }
            
            System.out.println("参数验证通过，开始检查用户名是否存在...");
            
            // 检查用户名是否已存在 - 使用简单的查询
            User existingUser = userMapper.selectByUsername(username);
            if (existingUser != null) {
                return Result.error("用户名已被注册");
            }
            
            System.out.println("用户名检查通过，开始检查邮箱...");
            
            // 检查邮箱是否已存在 - 使用简单的查询
            User existingEmail = userMapper.selectByEmail(email);
            if (existingEmail != null) {
                return Result.error("邮箱已被注册");
            }
            
            System.out.println("邮箱检查通过，开始创建用户...");
            
            // 创建新用户
            String md5Pwd = Md5Util.getMD5String(password);
            User user = new User();
            user.setUserName(username);
            user.setUserPassword(md5Pwd);
            user.setUserEmail(email);
            user.setUserRole("user");
            user.setUserStatus("0");
            
            System.out.println("准备保存用户: " + user);
            
            boolean saved = userService.save(user);
            if (saved) {
                System.out.println("用户保存成功");
                return Result.success("注册成功");
            } else {
                System.out.println("用户保存失败");
                return Result.error("注册失败");
            }
        } catch (Exception e) {
            System.err.println("注册异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("注册异常: " + e.getMessage());
        }
    }
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        try {
            System.out.println("收到登录请求: " + request);
            
            // 支持两种参数格式
            String username = request.get("username") != null ? request.get("username") : request.get("userName");
            String password = request.get("password") != null ? request.get("password") : request.get("userPassword");
            
            System.out.println("解析的参数 - username: " + username + ", password: " + password);
            
            // 参数验证
            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名或邮箱不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }
            
            System.out.println("参数验证通过，开始查找用户...");
            
            // 根据用户名或邮箱查找用户
            User user = null;
            
            // 先尝试通过用户名查找
            user = userMapper.selectByUsername(username);
            
            // 如果通过用户名没找到，尝试通过邮箱查找
            if (user == null) {
                user = userMapper.selectByEmail(username);
            }
            
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            System.out.println("用户查找成功，开始验证密码...");
            
            // 验证密码
            String inputMd5Pwd = Md5Util.getMD5String(password);
            // 支持两种密码格式：明文和MD5加密
            if (!inputMd5Pwd.equals(user.getUserPassword()) && !password.equals(user.getUserPassword())) {
                return Result.error("密码错误");
            }
            
            System.out.println("密码验证成功，开始生成token...");
            
            // 生成JWT token
            String token = jwtUtil.generateToken(user.getUserName(), user.getUserId());
            
            // 将token存储到Redis中，设置24小时过期
            String redisKey = "token:" + user.getUserName();
            redisUtil.set(redisKey, token, 24 * 60 * 60);
            
            // 将用户信息存储到Redis中，设置24小时过期
            String userInfoKey = "user:" + user.getUserName();
            Map<String, Object> userInfoMap = new HashMap<>();
            userInfoMap.put("userId", user.getUserId());
            userInfoMap.put("userName", user.getUserName());
            userInfoMap.put("userEmail", user.getUserEmail());
            userInfoMap.put("userRole", user.getUserRole());
            userInfoMap.put("userStatus", user.getUserStatus());
            redisUtil.set(userInfoKey, userInfoMap, 24 * 60 * 60);
            
            System.out.println("Token生成成功，准备返回用户信息...");
            
            // 登录成功，返回用户信息和token
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("userId", user.getUserId());
            responseData.put("userName", user.getUserName());
            responseData.put("userEmail", user.getUserEmail());
            responseData.put("userRole", user.getUserRole());
            responseData.put("userStatus", user.getUserStatus());
            responseData.put("token", token);
            
            return Result.success(responseData);
        } catch (Exception e) {
            System.err.println("登录异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("登录异常: " + e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null) {
                return Result.error("未提供访问令牌");
            }
            
            // 从token中获取用户名
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return Result.error("无效的访问令牌");
            }
            
            // 从Redis中删除token和用户信息
            String redisKey = "token:" + username;
            String userInfoKey = "user:" + username;
            
            redisUtil.delete(redisKey);
            redisUtil.delete(userInfoKey);
            
            return Result.success("注销成功");
        } catch (Exception e) {
            System.err.println("注销异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("注销异常: " + e.getMessage());
        }
    }
    
    @GetMapping("/current-user")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null) {
                return Result.error("未提供访问令牌");
            }
            
            // 从token中获取用户名
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return Result.error("无效的访问令牌");
            }
            
            // 从Redis中获取用户信息
            String userInfoKey = "user:" + username;
            Object userInfoObj = redisUtil.get(userInfoKey);
            
            if (userInfoObj == null) {
                return Result.error("用户信息已过期，请重新登录");
            }
            
            // 处理Redis返回的数据类型
            User userInfo;
            if (userInfoObj instanceof User) {
                userInfo = (User) userInfoObj;
            } else if (userInfoObj instanceof java.util.Map) {
                // 如果Redis返回的是Map，需要转换为User对象
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> userMap = (java.util.Map<String, Object>) userInfoObj;
                userInfo = new User();
                userInfo.setUserId(userMap.get("userId") != null ? Integer.valueOf(userMap.get("userId").toString()) : null);
                userInfo.setUserName((String) userMap.get("userName"));
                userInfo.setUserPassword((String) userMap.get("userPassword"));
                userInfo.setUserEmail((String) userMap.get("userEmail"));
                userInfo.setUserRole((String) userMap.get("userRole"));
                userInfo.setUserStatus((String) userMap.get("userStatus"));
            } else {
                return Result.error("用户信息格式错误");
            }
            
            return Result.success(userInfo);
        } catch (Exception e) {
            System.err.println("获取当前用户信息异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取当前用户信息异常: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户个人信息
     */
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            // 获取当前用户信息
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null) {
                return Result.error("未提供访问令牌");
            }
            
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return Result.error("无效的访问令牌");
            }
            
            // 从Redis中获取用户信息
            String userInfoKey = "user:" + username;
            Object userInfoObj = redisUtil.get(userInfoKey);
            if (userInfoObj == null) {
                return Result.error("用户信息已过期，请重新登录");
            }
            
            // 处理Redis返回的数据类型
            User currentUser;
            if (userInfoObj instanceof User) {
                currentUser = (User) userInfoObj;
            } else if (userInfoObj instanceof java.util.Map) {
                // 如果Redis返回的是Map，需要转换为User对象
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> userMap = (java.util.Map<String, Object>) userInfoObj;
                currentUser = new User();
                currentUser.setUserId(userMap.get("userId") != null ? Integer.valueOf(userMap.get("userId").toString()) : null);
                currentUser.setUserName((String) userMap.get("userName"));
                currentUser.setUserPassword((String) userMap.get("userPassword"));
                currentUser.setUserEmail((String) userMap.get("userEmail"));
                currentUser.setUserRole((String) userMap.get("userRole"));
                currentUser.setUserStatus((String) userMap.get("userStatus"));
            } else {
                return Result.error("用户信息格式错误");
            }
            
            // 更新用户信息
            String newUserName = request.get("userName");
            String newUserEmail = request.get("userEmail");
            
            if (newUserName != null && !newUserName.trim().isEmpty()) {
                currentUser.setUserName(newUserName.trim());
            }
            
            if (newUserEmail != null && !newUserEmail.trim().isEmpty()) {
                // 检查邮箱是否已被其他用户使用
                User existingUser = userMapper.selectByEmail(newUserEmail.trim());
                if (existingUser != null && !existingUser.getUserId().equals(currentUser.getUserId())) {
                    return Result.error("该邮箱已被其他用户使用");
                }
                currentUser.setUserEmail(newUserEmail.trim());
            }
            
            // 更新数据库
            int updateResult = userMapper.updateUserById(currentUser);
            if (updateResult <= 0) {
                return Result.error("更新用户信息失败");
            }
            
            // 更新Redis缓存
            redisUtil.set(userInfoKey, currentUser, 24 * 60 * 60); // 24小时过期
            
            return Result.success("个人信息更新成功");
        } catch (Exception e) {
            System.err.println("更新个人信息异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("更新个人信息异常: " + e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/change-password")
    public Result<String> changePassword(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            // 获取当前用户信息
            String token = httpRequest.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null) {
                return Result.error("未提供访问令牌");
            }
            
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return Result.error("无效的访问令牌");
            }
            
            // 直接从数据库获取用户信息（包含密码）
            User currentUser = userMapper.selectByUsername(username);
            if (currentUser == null) {
                return Result.error("用户不存在");
            }
            
            // 验证旧密码
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            String confirmPassword = request.get("confirmPassword");
            
            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                return Result.error("请输入当前密码");
            }
            
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error("请输入新密码");
            }
            
            if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
                return Result.error("请确认新密码");
            }
            
            if (!newPassword.equals(confirmPassword)) {
                return Result.error("两次输入的新密码不一致");
            }
            
            // 验证旧密码是否正确 - 支持明文和MD5两种格式
            String encryptedOldPassword = Md5Util.getMD5String(oldPassword.trim());
            String storedPassword = currentUser.getUserPassword();
            
            // 验证密码
            boolean passwordMatch = encryptedOldPassword.equals(storedPassword) || oldPassword.trim().equals(storedPassword);
            
            if (!passwordMatch) {
                return Result.error("当前密码不正确");
            }
            
            // 更新密码
            String encryptedNewPassword = Md5Util.getMD5String(newPassword.trim());
            currentUser.setUserPassword(encryptedNewPassword);
            
            // 更新数据库
            int updateResult = userMapper.updateUserById(currentUser);
            if (updateResult <= 0) {
                return Result.error("修改密码失败");
            }
            
            // 更新Redis缓存
            String userInfoKey = "user:" + username;
            redisUtil.set(userInfoKey, currentUser, 24 * 60 * 60);
            
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error("修改密码失败");
        }
    }
    
    /**
     * 获取用户借阅统计信息
     */
    @GetMapping("/borrow-stats")
    public Result<Map<String, Object>> getBorrowStats(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null) {
                return Result.error("未提供访问令牌");
            }
            
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return Result.error("无效的访问令牌");
            }
            
            // 从Redis中获取用户信息
            String userInfoKey = "user:" + username;
            Object userInfoObj = redisUtil.get(userInfoKey);
            if (userInfoObj == null) {
                return Result.error("用户信息已过期，请重新登录");
            }
            
            // 处理Redis返回的数据类型
            User currentUser;
            if (userInfoObj instanceof User) {
                currentUser = (User) userInfoObj;
            } else if (userInfoObj instanceof java.util.Map) {
                // 如果Redis返回的是Map，需要转换为User对象
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> userMap = (java.util.Map<String, Object>) userInfoObj;
                currentUser = new User();
                currentUser.setUserId(userMap.get("userId") != null ? Integer.valueOf(userMap.get("userId").toString()) : null);
                currentUser.setUserName((String) userMap.get("userName"));
                currentUser.setUserPassword((String) userMap.get("userPassword"));
                currentUser.setUserEmail((String) userMap.get("userEmail"));
                currentUser.setUserRole((String) userMap.get("userRole"));
                currentUser.setUserStatus((String) userMap.get("userStatus"));
            } else {
                return Result.error("用户信息格式错误");
            }
            
            Integer userId = currentUser.getUserId();
            
            // 这里可以调用BookController的统计方法，或者直接查询数据库
            // 为了简化，我们返回基本的用户信息
            Map<String, Object> stats = new HashMap<>();
            stats.put("userId", userId);
            stats.put("userName", currentUser.getUserName());
            stats.put("userEmail", currentUser.getUserEmail());
            stats.put("userRole", currentUser.getUserRole());
            stats.put("userStatus", currentUser.getUserStatus());
            
            return Result.success(stats);
        } catch (Exception e) {
            System.err.println("获取用户统计信息异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取用户统计信息异常: " + e.getMessage());
        }
    }
}