package com.petcare.shen.service;

import com.petcare.shen.entity.Customer;
import com.petcare.shen.entity.Role;
import com.petcare.shen.entity.User;
import com.petcare.shen.repository.CustomerRepository;
import com.petcare.shen.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private CustomerRepository customerRepo; // Cần cái này để lưu sang bảng Khách hàng

    @Override
    @Transactional // Đảm bảo lưu cả 2 bảng thành công hoặc cùng rollback
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");

        // 1. Xử lý bảng USERS (Để hệ thống cho phép đăng nhập)
        User user = processUserEntity(email, name, picture);

        // 2. Xử lý bảng CUSTOMERS (Để Lễ tân nhìn thấy thông tin)
        processCustomerEntity(user, name, picture);

        // 3. Cấp quyền CUSTOMER cho Security Context
        Set<GrantedAuthority> authorities = new HashSet<>(oauth2User.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("CUSTOMER"));

        return new DefaultOAuth2User(
                authorities,
                oauth2User.getAttributes(),
                userRequest.getClientRegistration().getProviderDetails().getUserInfoEndpoint()
                        .getUserNameAttributeName());
    }

    private User processUserEntity(String email, String name, String picture) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Nếu user cũ chưa có avatar, cập nhật từ Google
            if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
                user.setAvatar(picture);
            }
            // Đảm bảo role là CUSTOMER
            if (user.getRole() == null)
                user.setRole(Role.CUSTOMER);
        } else {
            // Tạo User mới (chỉ để login)
            user = new User();
            user.setEmail(email);
            user.setFullName(name);
            user.setRole(Role.CUSTOMER);
            user.setPasswordHash(""); // Google không có pass
            user.setIsActive(true);
            user.setAvatar(picture);
            // SĐT để null, sẽ bắt khách nhập sau
        }
        return userRepo.save(user);
    }

    private void processCustomerEntity(User user, String name, String picture) {
        // Tìm trong bảng Customer xem có email này chưa
        Optional<Customer> custOpt = customerRepo.findByEmail(user.getEmail());

        Customer customer;
        if (custOpt.isPresent()) {
            customer = custOpt.get();
            // Cập nhật lại tên nếu cần (hoặc giữ nguyên tùy nghiệp vụ)
            // customer.setFullName(name);
        } else {
            // Tạo mới Customer hoàn toàn
            customer = new Customer();
            customer.setEmail(user.getEmail());
            customer.setFullName(name);
            // Quan trọng: Google không trả về SĐT.
            // Nếu DB yêu cầu Not Null -> Phải set giá trị tạm hoặc sửa DB cho phép Null
            customer.setPhoneNumber(null);
            customer.setAddress(""); // Để trống để khách tự điền sau
            customer.setLoyaltyPoints(0);
            customer.setIsDeleted(false);
            // Liên kết với User ID vừa tạo (Nếu bảng Customer có cột UserId)
            // customer.setUser(user);
        }
        customerRepo.save(customer);
    }
}
// Forced recompile