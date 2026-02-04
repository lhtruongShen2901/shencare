package com.petcare.shen.service;

import com.petcare.shen.dto.PetDTO;
import com.petcare.shen.entity.Customer;
import com.petcare.shen.entity.Pet;
import com.petcare.shen.repository.CustomerRepository;
import com.petcare.shen.repository.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

@Service
@Transactional // Đảm bảo mọi thay đổi dữ liệu đều được Commit an toàn
public class PetService {

    @Autowired
    private PetRepository petRepo;

    @Autowired
    private CustomerRepository customerRepo;

    // 1. Thêm Thú Cưng Mới
    public void addPet(PetDTO dto) throws IOException {
        Customer owner = customerRepo.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Owner not found!"));

        Pet pet = new Pet();
        pet.setCustomer(owner);
        mapDtoToEntity(pet, dto); // Gọi hàm map dữ liệu chung

        // Các trường đặc thù khi tạo mới
        pet.setPetCode("P" + System.currentTimeMillis() % 10000000);
        pet.setIsDeleted(false); // Luôn đảm bảo là chưa xóa khi tạo mới

        // Xử lý ảnh
        String avatarFileName = saveImage(dto.getAvatarFile());
        if (avatarFileName != null) {
            pet.setAvatarUrl(avatarFileName);
        }

        petRepo.save(pet);
    }

    // 2. Lấy chi tiết Pet
    public Pet getPetById(Integer id) {
        return petRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet not found!"));
    }

    // 3. Cập nhật Pet
    public void updatePet(Integer petId, PetDTO dto) throws IOException {
        Pet pet = getPetById(petId);

        mapDtoToEntity(pet, dto); // Cập nhật thông tin chung

        // Xử lý ảnh: Chỉ cập nhật nếu có file mới gửi lên
        String newAvatar = saveImage(dto.getAvatarFile());
        if (newAvatar != null) {
            pet.setAvatarUrl(newAvatar);
        }

        petRepo.save(pet);
    }

    // 4. Xóa mềm Pet
    public void deletePet(Integer id) {
        Pet pet = getPetById(id);
        pet.setIsDeleted(true); // Soft Delete
        petRepo.save(pet);
    }

    // --- CÁC HÀM PHỤ TRỢ (HELPER METHODS) ---
    // Hàm map dữ liệu từ DTO sang Entity (Tránh lặp code)
    private void mapDtoToEntity(Pet pet, PetDTO dto) {
        pet.setPetName(dto.getPetName());
        pet.setSpecies(dto.getSpecies());
        pet.setBreed(dto.getBreed());
        pet.setSex(dto.getSex());
        pet.setColor(dto.getColor());
        pet.setCurrentWeight(dto.getCurrentWeight());
        pet.setDateOfBirth(dto.getDateOfBirth());
        pet.setMicrochipNo(dto.getMicrochipNo());
        pet.setIsSterilized(dto.getIsSterilized());
        pet.setTemperament(dto.getTemperament());
        pet.setAllergyDetails(dto.getAllergyDetails());
        pet.setChronicConditions(dto.getChronicConditions());
    }

    // Hàm lưu ảnh (Tách riêng để code gọn hơn)
    private String saveImage(MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String fileName = "pet_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get("./pet-photos");

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                return fileName; // Trả về tên file đã lưu
            }
        }
        return null; // Không có file hoặc file rỗng
    }
}
