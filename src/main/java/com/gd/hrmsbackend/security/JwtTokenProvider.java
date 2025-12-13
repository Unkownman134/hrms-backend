package com.gd.hrmsbackend.security; // 建议放在 security 包下

import com.gd.hrmsbackend.model.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
// import io.jsonwebtoken.io.Decoders; // 🌟 移除：不再需要 Base64 解码器
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * JWT Token 的生成和解析工具类
 */
@Component
public class JwtTokenProvider {

    // 🌟 从 application.properties 读取密钥和过期时间
    @Value("${jwt.secret:A_SECRET_KEY_THAT_IS_LONG_AND_SECURE_FOR_HRMS_APPLICATION_V1}")
    private String jwtSecret;

    @Value("${jwt.expiration.ms:86400000}") // 24小时 (24 * 60 * 60 * 1000)
    private long jwtExpirationMs;

    // --- 辅助方法：生成密钥 ---
    private Key key() {
        // 🌟 关键修正：不再对纯文本密钥进行 Base64 解码。直接将字符串转换为字节数组。
        // 解决了 "Illegal base64 character: '_'" 错误。
        // ⚠️ 建议密钥字符串长度在 32 位以上，以确保 HS256 算法的安全性。
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * 根据用户生成 JWT Token
     * @param user 登录成功的用户对象
     * @return JWT 字符串
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        // JWT Payload (载荷) 中存放了用户的主要信息
        return Jwts.builder()
                .setSubject(String.valueOf(user.getUserId())) // Subject (主体) 是用户 ID
                .claim("username", user.getUsername()) // 额外的自定义声明
                .claim("roleId", user.getRoleId()) // 角色 ID
                .claim("empId", user.getEmpId()) // 员工 ID
                .setIssuedAt(now) // 签发时间
                .setExpiration(expiryDate) // 过期时间
                .signWith(key(), SignatureAlgorithm.HS256) // 签名
                .compact();
    }

    // --- 解析 Token ---

    /**
     * 从 Token 中获取用户 ID (Subject)
     */
    public String getUserIdFromJwt(String token) {
        // 🌟 解析时使用相同的 key() 方法
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }
}