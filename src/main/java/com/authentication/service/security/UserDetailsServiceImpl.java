package com.authentication.service.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.authentication.service.model.CustomUserDetails;
import com.authentication.service.model.User;
import com.authentication.service.repository.UserRepository;



@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private UserRepository userRepo;
   
    @Override
	public UserDetails loadUserByUsername(String email)  {
	    User user = userRepo.findByEmail(email)
	            .orElseThrow(() -> new UsernameNotFoundException("JobSeeker not found with email: " + email));

	    return new CustomUserDetails(user);
	}

}