//package com.collage.managment.controller;
//
//import com.collage.managment.config.JwtUtil;
//import com.collage.managment.entity.User;
//import com.collage.managment.repo.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.Map;
//
//@RestController
//public class UserController {
//
//    @Autowired
//    private AuthenticationManager authenticationManager;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    @PostMapping("/register")
//    public String register(@RequestBody User user) {
//        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
//            return "User already exists";
//        }
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//        userRepository.save(user);
//        return "User registered successfully";
//    }
//
//
//        @PostMapping("/login")
//        public Map<String, String> login(@RequestBody Map<String, String> loginData) {
//            String email = loginData.get("email");
//            String password = loginData.get("password");
//    //        String authorities=loginData.get("authorities");
//
//            Authentication auth = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(email, password)
//            );
//
//            String authority=auth.getAuthorities();
//            String token = jwtUtil.generateToken(email,authority);
//
//            return Map.of("token", token);
//        }
//    }


package com.collage.managment.controller;

import com.collage.managment.DTO.UserDTO;
import com.collage.managment.DTO.UserProfileDTO;
import com.collage.managment.DTO.VerifyOptEmail;
import com.collage.managment.config.JwtUtil;
import com.collage.managment.entity.Authority;
import com.collage.managment.entity.Book;
import com.collage.managment.entity.User;
import com.collage.managment.entity.UserProfile;
import com.collage.managment.repo.UserProfileRepository;
import com.collage.managment.repo.UserRepository;
import com.collage.managment.service.BookService;
import com.collage.managment.service.EmailService;
import com.collage.managment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
public class UserController {

    @Autowired
    private BookService bookService;
    @Autowired
    private UserService userService;

    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    private Map<String, Integer> otpStorage = new HashMap<>();
    private Map<String, User> tempUserStorage  = new HashMap<>();

//    @PostMapping("/register")
//    public String register(@RequestBody User user) {
//        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
//            return "User already exists";
//        }
//
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//
//        if (user.getAuthorities() == null || user.getAuthorities().isEmpty()) {
//            Authority defaultRole = new Authority();
//            defaultRole.setAuthority("ROLE_USER");
//            defaultRole.setUser(user);
//
//            Set<Authority> roles = new HashSet<>();
//            roles.add(defaultRole);
//            user.setAuthorities(roles);
//        } else {
//            for (Authority auth : user.getAuthorities()) {
//                auth.setUser(user);
//            }
//        }
//
//        userRepository.save(user);
//        return "User registered successfully";
//    }


    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody User user) {

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists!");
        }
        int otp = emailService.sendOtp(user.getEmail());

        otpStorage.put(user.getEmail(), otp);

        tempUserStorage.put(user.getEmail(), user);

        return ResponseEntity.ok("OTP sent to your email. Please verify!");
    }


    @GetMapping("/register/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody VerifyOptEmail request) {

        String email = request.getEmail();
        int enteredOtp = request.getEnteredOtp();

        if (!otpStorage.containsKey(email)) {
            return ResponseEntity.badRequest().body("No OTP generated for this email. Please register again.");
        }
        int savedOtp = otpStorage.get(email);
        if (savedOtp != enteredOtp) {
            return ResponseEntity.badRequest().body("Invalid OTP. Please try again.");
        }
        User user = tempUserStorage.get(email);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getAuthorities() == null || user.getAuthorities().isEmpty()) {
            Authority defaultRole = new Authority();
            defaultRole.setAuthority("ROLE_USER");
            defaultRole.setUser(user);

            Set<Authority> roles = new HashSet<>();
            roles.add(defaultRole);
            user.setAuthorities(roles);
        }
        userRepository.save(user);
        otpStorage.remove(email);
        tempUserStorage.remove(email);
        return ResponseEntity.ok("Email verified! User registered successfully.");
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = user.getAuthorities().stream()
                .map(Authority::getAuthority)
                .collect(Collectors.toList());

        String token = jwtUtil.generateToken(email, roles);

        return Map.of("token", token);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getUsers() {
        return ResponseEntity.ok(userService.getAllUsersDTO());
    }


//    @PutMapping("/users/{id}/email")
//    public ResponseEntity<UserDTO> updateUserEmail(
//            @PathVariable Integer id,
//            @RequestBody UserDTO userDTO
//    ) {
//        UserDTO updatedUser = userService.updateUserEmail(id, userDTO);
//        return ResponseEntity.ok(updatedUser);
//    }

    @PostMapping("/user-profile")
    public ResponseEntity<UserProfile> saveProfile(
            @RequestParam("id") Integer id,
            @RequestParam("phone") Long phone,
            @RequestParam("address") String address,
            @RequestParam("dob") String dob,
            @RequestParam("gender") String gender,
            @RequestParam("profilePicture") MultipartFile file
    ) throws IOException {

        UserProfile profile = userService.saveProfile(id, phone, address, dob, gender, file);
        return ResponseEntity.ok(profile);
    }
    @GetMapping("/users/profiles")
    public ResponseEntity<List<UserProfileDTO>> getAllUserProfiles() {
        List<UserProfileDTO> profiles = userService.getAllUserProfiles();
        return ResponseEntity.ok(profiles);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserProfileDTO> updateUserProfile(
            @PathVariable Integer id,
            @RequestParam Long phone,
            @RequestParam String address,
            @RequestParam String dob,
            @RequestParam String gender,
            @RequestParam(required = false) MultipartFile profilePicture
    ) throws IOException {
        UserProfileDTO updatedProfile = userService.updateUserProfileWithFile(
                id, phone, address, dob, gender, profilePicture
        );
        return ResponseEntity.ok(updatedProfile);
    }


//book available hai ki nhi user show
    @GetMapping("/UserAllBookList")
    public ResponseEntity<List<Book>> fetchBook(){
        List<Book> list=bookService.getAllBook();
        return ResponseEntity.ok(list);
    }
}
