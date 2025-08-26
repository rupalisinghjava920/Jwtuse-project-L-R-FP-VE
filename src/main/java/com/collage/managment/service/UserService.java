package com.collage.managment.service;

import com.collage.managment.DTO.UserDTO;
import com.collage.managment.DTO.UserProfileDTO;
import com.collage.managment.config.JwtUtil;
import com.collage.managment.entity.User;
import com.collage.managment.entity.UserProfile;
import com.collage.managment.repo.UserProfileRepository;
import com.collage.managment.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    //get all user details
    public List<UserDTO> getAllUsersDTO() {
        return userRepository.findAll()
                .stream()
                .map(user -> new UserDTO(user.getId(),user.getName(), user.getEmail()))
                .collect(Collectors.toList());
    }

//update user
//public UserDTO updateUserEmail(Integer id, UserDTO userDTO) {
//    User user = userRepository.findById(id)
//            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
//
//    user.setEmail(userDTO.getEmail());
//    user.setName(userDTO.getName());
//
//    User savedUser = userRepository.save(user);
//
//    UserDTO updatedDTO = new UserDTO();
//    updatedDTO.setId(savedUser.getId());
//    updatedDTO.setName(savedUser.getName());
//    updatedDTO.setEmail(savedUser.getEmail());
//
//    return updatedDTO;
//}

  //userprofile is saved code
    public UserProfile saveProfile(Integer id, Long phone, String address, String dob,
                                   String gender, MultipartFile file) throws IOException {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        String filePath = uploadDir + fileName;
        file.transferTo(new File(filePath));

        UserProfile profile = new UserProfile();
        profile.setPhone(phone);
        profile.setAddress(address);
        profile.setDob(dob);
        profile.setGender(gender);
        profile.setProfilePicture(filePath);
        profile.setUser(user);

        user.setProfile(profile);
        userRepository.save(user);

        return profile;
    }
//get userprofile details
    public List<UserProfileDTO> getAllUserProfiles() {
        List<User> users = userRepository.findAll();

        return users.stream().map(user -> {
            UserProfile profile = user.getProfile();

            return new UserProfileDTO(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    profile != null ? profile.getPhone() : null,
                    profile != null ? profile.getAddress() : null,
                    profile != null ? profile.getDob() : null,
                    profile != null ? profile.getGender() : null,
                    profile != null ? profile.getProfilePicture() : null
            );
        }).collect(Collectors.toList());
    }

    //update userprofile details
    public UserProfileDTO updateUserProfileWithFile(Integer id, Long phone, String address, String dob,
                                                    String gender, MultipartFile file) throws IOException {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
        }
        profile.setPhone(phone);
        profile.setAddress(address);
        profile.setDob(dob);
        profile.setGender(gender);

        if (file != null && !file.isEmpty()) {
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String filePath = uploadDir + fileName;
            file.transferTo(new File(filePath));

            profile.setProfilePicture(filePath);
        }

        // Save user with updated profile
        user.setProfile(profile);
        userRepository.save(user);

        // Return DTO
        return new UserProfileDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                profile.getPhone(),
                profile.getAddress(),
                profile.getDob(),
                profile.getGender(),
                profile.getProfilePicture()
        );
    }

}

