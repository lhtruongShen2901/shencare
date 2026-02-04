package com.petcare.shen.service;

import com.petcare.shen.dto.RegisterRequest; // Dùng 1 loại DTO thống nhất
import com.petcare.shen.dto.UserCreateDTO;
import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DoctorProfileRepository doctorProfileRepo;
    @Autowired
    private ReceptionistProfileRepository receptionistProfileRepo;
    @Autowired
    private UserAuditLogRepository auditLogRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // =========================================================================
    // 1. ĐĂNG KÝ KHÁCH HÀNG (PUBLIC) - ĐÃ CÓ CHECK TRÙNG
    // =========================================================================
    public void registerCustomer(RegisterRequest request) {
        // A. Check duplicate Phone (Sanitized)
        String phone = request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : "";
        if (customerRepository.findByPhoneNumber(phone).isPresent()) {
            throw new RuntimeException("Phone number " + phone + " is already registered!");
        }

        // B. Check duplicate Email (Sanitized)
        String email = request.getEmail() != null ? request.getEmail().trim() : "";
        if (!email.isEmpty()) {
            if (customerRepository.findByEmail(email).isPresent()) {
                throw new RuntimeException("Email " + email + " is already used!");
            }
        }

        // C. Tạo mới
        Customer customer = new Customer();
        customer.setFullName(request.getFullName());
        customer.setPhoneNumber(phone);
        customer.setEmail(email);
        customer.setAddress(request.getAddress()); // Đã có address từ Request

        // Hash password (Use trimmed)
        customer.setPasswordHash(passwordEncoder.encode(request.getPassword().trim()));

        customer.setRole("CUSTOMER");
        customer.setIsDeleted(false);

        customerRepository.save(customer);
    }
    // =========================================================================
    // 2. QUẢN LÝ NHÂN VIÊN (INTERNAL)
    // =========================================================================

    // Tạo nhân viên mới
    public void createUser(UserCreateDTO dto) throws IOException {
        // Validation
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email " + dto.getEmail() + " already exists!");
        }
        if (userRepository.findByPhoneNumber(dto.getPhoneNumber()).isPresent()) {
            throw new RuntimeException("Phone number " + dto.getPhoneNumber() + " is already registered!");
        }
        if (userRepository.findByCitizenId(dto.getCitizenId()).isPresent()) {
            throw new RuntimeException("Citizen ID " + dto.getCitizenId() + " already exists!");
        }

        // Tạo User
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(dto.getRole());
        user.setCitizenId(dto.getCitizenId());
        user.setIsActive(true);
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode("123456"));
        } else {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        // Upload Avatar
        if (dto.getAvatarFile() != null && !dto.getAvatarFile().isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + dto.getAvatarFile().getOriginalFilename();
            Path uploadPath = Paths.get("./user-photos");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            try (InputStream inputStream = dto.getAvatarFile().getInputStream()) {
                Files.copy(inputStream, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                user.setAvatar(fileName);
            }
        }

        User savedUser = userRepository.save(user);

        // Lưu Profile chuyên môn
        if (dto.getRole() == Role.DOCTOR) {
            DoctorProfile profile = new DoctorProfile();
            profile.setUser(savedUser);
            profile.setLicenseNumber(dto.getLicenseNumber());
            profile.setSpecialization(dto.getSpecialization());
            profile.setDegree(dto.getDegree());
            profile.setUniversity(dto.getUniversity());
            profile.setYearOfExperience(dto.getYearOfExperience());
            doctorProfileRepo.save(profile);
        } else if (dto.getRole() == Role.RECEPTIONIST) {
            ReceptionistProfile profile = new ReceptionistProfile();
            profile.setUser(savedUser);
            profile.setDegree(dto.getReceptionDegree());
            profile.setUniversity(dto.getReceptionUniversity());
            profile.setForeignLanguage(dto.getForeignLanguage());
            profile.setYearOfExperience(dto.getReceptionExp());
            receptionistProfileRepo.save(profile);
        }
    }

    // Cập nhật nhân viên (Có ghi log)
    public void updateUser(Integer userId, UserCreateDTO dto, String adminEmail) throws IOException {
        User user = getUserById(userId);
        StringBuilder changes = new StringBuilder();

        // 1. Check duplicates on update (Phone, ID, Email)
        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().equals(user.getPhoneNumber())) {
            Optional<User> existing = userRepository.findByPhoneNumber(dto.getPhoneNumber());
            if (existing.isPresent() && !existing.get().getUserId().equals(userId)) {
                throw new RuntimeException("Phone number is already used by another staff!");
            }
            changes.append("Phone: ").append(user.getPhoneNumber()).append(" -> ").append(dto.getPhoneNumber())
                    .append("; ");
            user.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getEmail() != null && !dto.getEmail().equals(user.getEmail())) {
            Optional<User> existing = userRepository.findByEmail(dto.getEmail());
            if (existing.isPresent() && !existing.get().getUserId().equals(userId)) {
                throw new RuntimeException("Email is already used by another account!");
            }
            changes.append("Email: ").append(user.getEmail()).append(" -> ").append(dto.getEmail()).append("; ");
            user.setEmail(dto.getEmail());
        }

        if (dto.getCitizenId() != null && !dto.getCitizenId().equals(user.getCitizenId())) {
            Optional<User> existing = userRepository.findByCitizenId(dto.getCitizenId());
            if (existing.isPresent() && !existing.get().getUserId().equals(userId)) {
                throw new RuntimeException("Citizen ID already exists!");
            }
            changes.append("Citizen ID changed; ");
            user.setCitizenId(dto.getCitizenId());
        }

        // 2. Update other info
        if (!user.getFullName().equals(dto.getFullName())) {
            changes.append("Name: ").append(user.getFullName()).append(" -> ").append(dto.getFullName()).append("; ");
            user.setFullName(dto.getFullName());
        }

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            changes.append("Password changed; ");
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getAvatarFile() != null && !dto.getAvatarFile().isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + dto.getAvatarFile().getOriginalFilename();
            Path uploadPath = Paths.get("./user-photos");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            try (InputStream inputStream = dto.getAvatarFile().getInputStream()) {
                Files.copy(inputStream, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                user.setAvatar(fileName);
                changes.append("Avatar updated; ");
            }
        }

        // 3. Cập nhật Profile chuyên môn
        if (user.getRole() == Role.DOCTOR) {
            DoctorProfile dp = doctorProfileRepo.findAll().stream()
                    .filter(p -> p.getUser().getUserId().equals(userId)).findFirst().orElse(new DoctorProfile());
            if (dp.getProfileId() == null) {
                dp.setUser(user);
            }

            dp.setLicenseNumber(dto.getLicenseNumber());
            dp.setSpecialization(dto.getSpecialization());
            dp.setDegree(dto.getDegree());
            dp.setUniversity(dto.getUniversity());
            dp.setYearOfExperience(dto.getYearOfExperience());
            doctorProfileRepo.save(dp);
        } else if (user.getRole() == Role.RECEPTIONIST) {
            ReceptionistProfile rp = receptionistProfileRepo.findAll().stream()
                    .filter(p -> p.getUser().getUserId().equals(userId)).findFirst().orElse(new ReceptionistProfile());
            if (rp.getProfileId() == null) {
                rp.setUser(user);
            }

            rp.setDegree(dto.getReceptionDegree());
            rp.setUniversity(dto.getReceptionUniversity());
            rp.setForeignLanguage(dto.getForeignLanguage());
            rp.setYearOfExperience(dto.getReceptionExp());
            receptionistProfileRepo.save(rp);
        }

        userRepository.save(user);

        // Ghi log audit
        if (changes.length() > 0) {
            UserAuditLog log = new UserAuditLog(user.getUserId(), "UPDATE", changes.toString(), adminEmail);
            auditLogRepo.save(log);
        }
    }

    // Helper methods
    public User getUserById(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("Staff not found!"));
    }

    public void toggleUserStatus(Integer userId) {
        User user = getUserById(userId);
        if (user.getRole() == Role.ADMIN) {
            return; // Bảo vệ Admin
        }
        user.setIsActive(!user.getIsActive());
        userRepository.save(user);
    }

    public void deleteUser(Integer id, String adminEmail) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    public List<UserAuditLog> getAuditLogs(Integer userId) {
        return auditLogRepo.findByTargetUserIdOrderByChangedAtDesc(userId);
    }
}
