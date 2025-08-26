package com.collage.managment;
//
//import com.collage.managment.entity.Authority;
//import com.collage.managment.entity.User;
//import com.collage.managment.repo.AuthorityRepository;
//import com.collage.managment.repo.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.util.Collection;
//import java.util.Collections;
//import java.util.Optional;
//
//@SpringBootApplication
//public class DemoApplication implements CommandLineRunner {
//
//	@Autowired
//	private UserRepository userRepository;
//
//	@Autowired
//	private AuthorityRepository authorityRepository;
//
//	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//
//	public static void main(String[] args) {
//		SpringApplication.run(DemoApplication.class, args);
//	}
//
//
//	@Override
//	public void run(String... args) {
//		createAdminUser();
//	}
//
//	private void createAdminUser() {
//
//		Optional<Authority> adminAuthorityOpt = authorityRepository.findByAuthority("ROLE_ADMIN");
//		Authority authority=adminAuthorityOpt.orElseGet(()->{
//			Authority authority1=new Authority();
//			authority1.setAuthority("ROLE_ADMIN");
//			return authorityRepository.save(authority1);
//		});
//
//		Optional<User> existingAdmin=userRepository.findByEmail("admin@gmail.com");
//		if(existingAdmin.isPresent()){
//			System.out.println("Admin user already exists !");
//			return;
//		}
//
//		//create new admin role
//
//		User adminUser=new User();
//		adminUser.setName("Admin");
//		adminUser.setName("admin@gmail.com");
//		adminUser.setPassword(passwordEncoder.encode("admin1234"));
//		adminUser.setAuthorities(Collections.singleton(authority));
//		userRepository.save(adminUser);
//		System.out.println("Default Admin User created successfully!");
//	}
//}


import com.collage.managment.entity.Authority;
import com.collage.managment.entity.User;
import com.collage.managment.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Override
	public void run(String... args) {

		String email = "admin@gmail.com";

		if (userRepository.findByEmail(email).isPresent()) {
			System.out.println("Admin already exists with email: " + email);
		} else {
			// Create default admin user
			User admin = new User();
			admin.setName("Admin");
			admin.setEmail(email);
			admin.setPassword(passwordEncoder.encode("admin123"));

			Authority authority = new Authority();
			authority.setAuthority("ROLE_ADMIN");
			authority.setUser(admin);
			admin.setAuthorities(new HashSet<>(Collections.singletonList(authority)));
			userRepository.save(admin);

			System.out.println("Default Admin created successfully!");
		}
	}
}
