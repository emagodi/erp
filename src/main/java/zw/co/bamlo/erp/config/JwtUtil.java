//package zw.co.tarld.recruitment.config;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//
//import org.springframework.stereotype.Component;
//
//import java.security.Key;
//
//@Component
//public class JwtUtil {
//
//    public Long extractCompanyId(String token) {
//        Claims claims = Jwts.parser()
//                .setSigningKey(getSigningKey())
//                .parseClaimsJws(token)
//                .getBody();
//        return Long.valueOf(claims.get("companyId").toString());
//    }
//
//    private Key getSigningKey() {
//        String hexKey = "586B633834416E396D7436753879382F423F4428482B4C6250655367566B5970"; // Hex key
//        byte[] keyBytes = new byte[hexKey.length() / 2];
//        for (int i = 0; i < keyBytes.length; i++) {
//            keyBytes[i] = (byte) ((Character.digit(hexKey.charAt(i * 2), 16) << 4)
//                    + Character.digit(hexKey.charAt(i * 2 + 1), 16));
//        }
//        return Keys.hmacShaKeyFor(keyBytes);
//    }
//}

package zw.co.bamlo.erp.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
public class JwtUtil {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey; // Make sure to read the secret key from properties

    public Long extractCompanyId(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(getSigningKey())
                .parseClaimsJws(token)
                .getBody();
        return Long.valueOf(claims.get("companyId").toString());
    }

    private Key getSigningKey() {
        byte[] keyBytes = new byte[secretKey.length() / 2];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) ((Character.digit(secretKey.charAt(i * 2), 16) << 4)
                    + Character.digit(secretKey.charAt(i * 2 + 1), 16));
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}