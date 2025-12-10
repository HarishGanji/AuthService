package com.authentication.service.serviceimplementation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.authentication.service.dtos.AuthResponse;
import com.authentication.service.dtos.LoginRequest;
import com.authentication.service.dtos.RegisterRequest;
import com.authentication.service.enums.Role;
import com.authentication.service.model.CustomUserDetails;
import com.authentication.service.model.User;
import com.authentication.service.repository.UserRepository;
import com.authentication.service.security.JwtUtil;
import com.authentication.service.security.UserDetailsServiceImpl;
import com.authentication.service.service.AuthService;
import org.springframework.security.core.userdetails.UserDetails;

@Service
public class AuthServiceImpl implements AuthService {

	private final UserRepository repo;
	private final PasswordEncoder encoder;
	private final JwtUtil jwtUtil;
	private final AuthenticationManager authenticationManager;
	@Autowired
    private UserDetailsServiceImpl userDetailsService;

	public AuthServiceImpl(UserRepository repo, PasswordEncoder encoder, JwtUtil jwtUtil,
			AuthenticationManager authenticationManager) {
		this.repo = repo;
		this.encoder = encoder;
		this.jwtUtil = jwtUtil;
		this.authenticationManager = authenticationManager;
	}

	@Override
	public AuthResponse register(RegisterRequest request) {

		if (repo.findByEmail(request.getEmail()).isPresent()) {
			return AuthResponse.builder().message("User already exists").token(null).build();
		}

		User user = User.builder().fullName(request.getName()).email(request.getEmail())
				.password(encoder.encode(request.getPassword())).role(Role.USER).build();

		// ✅ Save user
		repo.save(user);

		return AuthResponse.builder().message("Registration Successfull").token(null).build();

	}

	@Override
	public AuthResponse login(LoginRequest request) {

		try {
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
		} catch (BadCredentialsException ex) {
			throw new RuntimeException("Invalid email or password");
		}

		User user = repo.findByEmail(request.getEmail()).orElseThrow(() -> new RuntimeException("User not found"));

		// 🔥 FIXED: Use correct method
		String token = jwtUtil.generateToken(new CustomUserDetails(user));

		return AuthResponse.builder().message("Login successfull").token(token).build();
	}

	@Override
	public AuthResponse validateToken(String token) {
	    try {
	        String email = jwtUtil.extractUser(token);
	        User user = repo.findByEmail(email)
	                        .orElseThrow(() -> new RuntimeException("User not found"));

	        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
	        boolean isValid = jwtUtil.isValidToken(token, userDetails);

	        if (isValid) {
	            return AuthResponse.builder()
	                    .token(token)
	                    .message("Token is valid ✅")
	                    .userId(user.getUserId())
	                    .build();
	        } else {
	            return AuthResponse.builder()
	                    .message("Invalid or expired token ❌")
	                    .build();
	        }

	    } catch (Exception e) {
	        return AuthResponse.builder()
	                .message("Invalid token format or expired ❌")
	                .build();
	    }
	}

	
	
//	@Override
//	public AuthResponse validateToken(String token) {
//		try {
//			// 1️⃣ Check if expired
//			if (jwtUtil.isTokenExpire(token)) {
//				return AuthResponse.builder().message("Token is expired").token(token).build();
//			}
//
//			// 2️⃣ Extract user details from token
//			String email = jwtUtil.extractEmail(token);
////			String role = jwtUtil.extractRole(token);
////			String userId = jwtUtil.extractUserId(token);
//
//			// 3️⃣ Validate user exists in DB
//			User user = repo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
//
//			// 4️⃣ Return valid response
//			return AuthResponse.builder().token(token).message("Token is valid").build();
//
//		} catch (Exception e) {
//			return AuthResponse.builder().token(token).message("Invalid token: " + e.getMessage()).build();
//		}
//	}

	@Override
	public void logout(String token) {
		// TODO Auto-generated method stub

	}

}
