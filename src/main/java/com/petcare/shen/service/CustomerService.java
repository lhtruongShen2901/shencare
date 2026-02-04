package com.petcare.shen.service;

import com.petcare.shen.dto.CustomerDTO;
import com.petcare.shen.entity.Customer;
import com.petcare.shen.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 1. Import cái này

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 1. Tìm kiếm Khách hàng (ĐÃ SỬA LỖI LAZY LOAD)
    @Transactional // 2. Thêm Transactional để giữ kết nối DB
    public Page<Customer> searchCustomers(String keyword, Pageable pageable) {
        Page<Customer> page = customerRepo.searchCustomers(keyword, pageable);

        // 3. "Touch" vào dữ liệu để ép tải danh sách Pets trong khi Transaction còn mở
        page.getContent().forEach(customer -> customer.getPets().size());

        return page;
    }

    // 2. Lấy chi tiết khách hàng
    @Transactional // Thêm luôn cho hàm này để tránh lỗi tương tự ở trang Detail
    public Customer getCustomerById(Integer id) {
        Customer customer = customerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found!"));

        // Ép tải Pets để trang Detail hiển thị được
        customer.getPets().size();

        return customer;
    }

    // 3. Tạo mới Khách hàng
    public Customer createCustomer(CustomerDTO dto) {
        String phone = dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : "";

        // Check trùng SĐT
        if (customerRepo.findByPhoneNumber(phone).isPresent()) {
            throw new RuntimeException("Phone number " + phone + " already exists!");
        }

        Customer customer = new Customer();
        customer.setFullName(dto.getFullName());
        customer.setPhoneNumber(phone);
        customer.setEmail(dto.getEmail());
        customer.setAddress(dto.getAddress());
        customer.setNotes(dto.getNotes()); // Lưu ghi chú
        customer.setLoyaltyPoints(0); // Mặc định 0 điểm

        // Mật khẩu mặc định là SĐT (đã trim)
        customer.setPasswordHash(passwordEncoder.encode(phone));
        customer.setRole("CUSTOMER");
        customer.setIsDeleted(false);

        // Handle Avatar Upload
        if (dto.getAvatarFile() != null && !dto.getAvatarFile().isEmpty()) {
            try {
                String fileName = org.springframework.util.StringUtils
                        .cleanPath(dto.getAvatarFile().getOriginalFilename());
                String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                customer.setAvatar(uniqueFileName);

                String uploadDir = "user-photos";
                com.petcare.shen.util.FileUploadUtil.saveFile(uploadDir, uniqueFileName, dto.getAvatarFile());
            } catch (java.io.IOException e) {
                e.printStackTrace(); // Log error but don't stop creation
            }
        }

        return customerRepo.save(customer);
    }

    // 5. Cập nhật Khách hàng (FULL)
    public void updateCustomer(Integer id, CustomerDTO dto) {
        Customer customer = getCustomerById(id);

        String newPhone = dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : "";
        String currentPhone = customer.getPhoneNumber() != null ? customer.getPhoneNumber() : "";

        // 1. Check trùng SĐT (nếu đổi số khác và số mới không rỗng)
        if (!currentPhone.equals(newPhone) && !newPhone.isEmpty()) {
            // Kiểm tra xem số mới có thuộc về ai khác không?
            java.util.Optional<Customer> existingOwner = customerRepo.findByPhoneNumber(newPhone);
            if (existingOwner.isPresent()) {
                // Nếu tìm thấy, và ID khác ID hiện tại
                if (!existingOwner.get().getCustomerId().equals(id)) {
                    throw new RuntimeException("Phone number " + newPhone + " is already used by another customer!");
                }
            }
        }

        // 2. Check trùng Email (nếu có nhập và khác email cũ)
        String newEmail = dto.getEmail() != null ? dto.getEmail().trim() : "";
        String currentEmail = customer.getEmail() != null ? customer.getEmail() : "";

        if (!newEmail.isEmpty() && !currentEmail.equals(newEmail)) {
            java.util.Optional<Customer> existingEmail = customerRepo.findByEmail(newEmail);
            if (existingEmail.isPresent()) {
                if (!existingEmail.get().getCustomerId().equals(id)) {
                    throw new RuntimeException("Email " + newEmail + " is already used by another customer!");
                }
            }
        }

        customer.setFullName(dto.getFullName());
        customer.setPhoneNumber(newPhone);
        customer.setAddress(dto.getAddress());
        customer.setEmail(newEmail);
        customer.setNotes(dto.getNotes());

        // Handle Avatar Update
        if (dto.getAvatarFile() != null && !dto.getAvatarFile().isEmpty()) {
            try {
                String fileName = org.springframework.util.StringUtils
                        .cleanPath(dto.getAvatarFile().getOriginalFilename());
                String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                customer.setAvatar(uniqueFileName);

                String uploadDir = "user-photos";
                com.petcare.shen.util.FileUploadUtil.saveFile(uploadDir, uniqueFileName, dto.getAvatarFile());
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }

        // Không đổi điểm tích lũy ở đây (dùng luồng khác)

        customerRepo.save(customer);
    }

    // 6. Xóa mềm Khách hàng (IsDeleted = true)
    public void deleteCustomer(Integer id) {
        Customer customer = getCustomerById(id);
        customer.setIsDeleted(true);
        // Xóa luôn thú cưng của khách này
        customer.getPets().forEach(pet -> pet.setIsDeleted(true));
        customerRepo.save(customer);
    }
}
