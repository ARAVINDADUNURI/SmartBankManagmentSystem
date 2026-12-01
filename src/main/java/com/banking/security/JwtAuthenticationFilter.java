package com.banking.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	
	private final JwtService jwtService;
	
	public JwtAuthenticationFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}
	
	@Autowired
	private CustomerUserDetailsService userDetailsService;
	
//	This dofilter API call which applies for every API Call.
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
	   
	    System.out.println("JWT FILTER EXECUTED");
		
//		getting authorization 
		final String authHeader = request.getHeader("Authorization");
		
		System.out.println("AUTH HEADER: " + authHeader);
	    System.out.println("REQUEST URL: " + request.getRequestURI());
		
		final String token;
		final String userName;
		
//		check for auth header and bearer token 
		if(! StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
//			Moving to the next filter
			filterChain.doFilter(request, response);
			return;
			
			
		}
		
//		imtimating that JWTtoken starts from 7Ahh th index
		token = authHeader.substring(7);	
//		getting username from payload
		try {
		userName = jwtService.extractUserName(token);
//		check for username in securitycontext holder
		if(userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			
			UserDetails userDetails =
					userDetailsService.loadUserByUsername(userName);
			
			boolean valid = jwtService.isTokenValid(token, userDetails.getUsername());

			System.out.println("JWT VALID: " + valid);
			System.out.println("USER AUTHORITIES: " + userDetails.getAuthorities());

			if (valid) {
			    		
//			creating token for valid user 
			UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken
																(userDetails,null, userDetails.getAuthorities());
			
			SecurityContextHolder.getContext().setAuthentication(authToken);

			System.out.println("AUTHENTICATION SET SUCCESSFULLY");

		}
		}
		}catch(Exception e) {
			SecurityContextHolder.clearContext();
		}
		filterChain.doFilter(request, response);
	
	}

}
