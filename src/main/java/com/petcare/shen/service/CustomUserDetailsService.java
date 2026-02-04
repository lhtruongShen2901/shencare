//Logic kiểm tra đăng nhập (quét cả 2 bảng Users và Customers).
package com.petcare.shen.service;

import com.petcare.shen.entity.Customer;
import com.petcare.shen.entity.User;
import com.petcare.shen.repository.CustomerRepository;
import com.petcare.shen.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository; // Inject thêm cái này

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Tìm trong bảng Users (Nhân viên) trước
        Optional<User> staff = userRepository.findByEmail(email);
        if (staff.isPresent()) {
            User u = staff.get();
            return new org.springframework.security.core.userdetails.User(
                    u.getEmail(),
                    u.getPasswordHash(),
                    u.getIsActive(),
                    true, true, true,
                    Collections.singletonList(new SimpleGrantedAuthority(u.getRole().name())));
        }

        // 2. Nếu không phải nhân viên, tìm trong bảng Customers (Email hoặc SĐT)
        Optional<Customer> customer = customerRepository.findByEmailOrPhoneNumber(email);
        if (customer.isPresent()) {
            Customer c = customer.get();
            // Nếu khách chưa có pass (khách cũ) -> không cho login
            if (c.getPasswordHash() == null) {
                throw new UsernameNotFoundException("Khách hàng này chưa kích hoạt tài khoản online");
            }

            return new org.springframework.security.core.userdetails.User(
                    c.getEmail() != null && !c.getEmail().isEmpty() ? c.getEmail() : c.getPhoneNumber(),
                    c.getPasswordHash(), // Pass của bảng Customer
                    !c.getIsDeleted(), // Active nếu chưa bị xóa
                    true, true, true,
                    Collections.singletonList(new SimpleGrantedAuthority("CUSTOMER")));
        }

        throw new UsernameNotFoundException("Không tìm thấy tài khoản: " + email);
    }
}