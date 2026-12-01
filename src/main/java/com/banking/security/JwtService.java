package com.banking.security;


import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtService {
	
//	getting values from Aplplication.properties File
	@Value("${jwt.secret}")
	private String secretKeyBase64;
	
	@Value("${jwt.expiration}")
	private long jwtExpiration;

	public String extractUserName(String token) {

		return extractClaim(token, Claims :: getSubject);
	}
	
	public<T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}
	
//	generating Token with username
	public String generateToken(String userName) {
		return generateToken(new HashMap<>(), userName);
	}
//	used to pass extra information
	public String generateToken(Map<String, Object> extraClaims, String userName) {
		return buildToken(extraClaims, userName, jwtExpiration);
	}

//	seeking inputs to build a token
	private String buildToken(Map<String, Object> extraClaims, String userName, long expiration) {
			
		return Jwts.builder()
				.claims(extraClaims)
				.subject(userName)
				.issuedAt(new Date(System.currentTimeMillis() ))
				.expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getSignInKey())
				.compact();
				
	}
	
//	validating extract username(token username) with userName passed by us
	public boolean isTokenValid(String token, String userName) {
		
		try {
		final String userNameFromToken = extractUserName(token);
		
		return (userNameFromToken.equals(userName) && !isTokenExpired(token));
	} catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
		return false;
	  }
	}
	
//	check for validating token expiry time
	private  boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	
	private Date extractExpiration(String Token) {
		return extractClaim(Token, Claims :: getExpiration);
	}
	
//	returns paylod json data by verifying signUpkey
	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(getSignInKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
	
//	returns a secret key
	private SecretKey getSignInKey() {
		byte[] keyBytes = Decoders.BASE64.decode(secretKeyBase64);
		
		return Keys.hmacShaKeyFor(keyBytes);
		
	}

}
