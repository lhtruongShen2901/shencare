package com.petcare.shen.service;

import com.petcare.shen.dto.BookingDTO;
import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import org.hibernate.Hibernate; // [QUAN TRỌNG] Import này để fix lỗi Lazy
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepo;
    @Autowired
    private CustomerRepository customerRepo;
    @Autowired
    private PetRepository petRepo;
    @Autowired
    private ServiceRepository serviceRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private PaymentRepository paymentRepo;

    // =========================================================================
    // 1. NGHIỆP VỤ TẠO LỊCH HẸN (CORE)
    // =========================================================================
    public void createBooking(BookingDTO dto, Integer receptionistId) {
        // A. Validate Entity
        Customer customer = customerRepo.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Khách hàng không tồn tại!"));

        Pet pet;
        if (dto.getPetId() != null && dto.getPetId() > 0) {
            // Existing Pet
            pet = petRepo.findById(dto.getPetId())
                    .orElseThrow(() -> new RuntimeException("Thú cưng không tồn tại!"));
        } else {
            // Create Quick Pet
            pet = new Pet();
            pet.setCustomer(customer);
            pet.setIsDeleted(false);
            // Generate unique PetCode
            pet.setPetCode("P" + System.currentTimeMillis() + (int) (Math.random() * 100));

            if (dto.getPetId() == -1) { // Quick Dog
                pet.setPetName("My Dog");
                pet.setSpecies("Dog");
            } else if (dto.getPetId() == -2) { // Quick Cat
                pet.setPetName("My Cat");
                pet.setSpecies("Cat");
            } else if (dto.getPetId() == -3) { // Custom New Pet
                if (dto.getNewPetName() == null || dto.getNewPetName().isEmpty()) {
                    throw new RuntimeException("Vui lòng nhập tên thú cưng!");
                }
                pet.setPetName(dto.getNewPetName());
                pet.setSpecies(dto.getNewPetSpecies());
            } else {
                throw new RuntimeException("Vui lòng chọn thú cưng!");
            }
            pet = petRepo.save(pet);
        }

        ServiceEntity service = serviceRepo.findById(dto.getServiceId())
                .orElseThrow(() -> new RuntimeException("Dịch vụ không tồn tại!"));

        // B. Tính toán thời gian
        LocalTime startTime = dto.getStartTime();
        int duration = (service.getDurationMinutes() != null) ? service.getDurationMinutes() : 30;
        LocalTime endTime = startTime.plusMinutes(duration);

        // Validate quá khứ
        if (dto.getBookingDate().isEqual(LocalDate.now()) && startTime.isBefore(LocalTime.now())) {
            throw new RuntimeException("Không thể đặt lịch trong quá khứ!");
        }

        // D. Khởi tạo Booking Object trước
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setPet(pet);
        booking.setService(service);

        // C. Xử lý Bác sĩ & Check Trùng
        if (dto.getDoctorId() != null) {
            User doctor = userRepo.findById(dto.getDoctorId())
                    .orElseThrow(() -> new RuntimeException("Bác sĩ không tồn tại!"));

            // Check Trùng (nếu có bác sĩ)
            if (!Boolean.TRUE.equals(dto.getIsEmergency())) {
                boolean isConflict = bookingRepo.existsConflictingBooking(
                        dto.getDoctorId(),
                        dto.getBookingDate(),
                        startTime,
                        endTime);

                if (isConflict) {
                    throw new RuntimeException("Bác sĩ " + doctor.getFullName()
                            + " bận từ " + startTime + " đến " + endTime
                            + ". Vui lòng chọn giờ khác hoặc tick 'Khẩn cấp'.");
                }
            }
            booking.setDoctor(doctor);
        } else {
            // [FIX] DB forbids NULL DoctorId. Auto-assign the first active doctor.
            List<User> activeDoctors = userRepo.findByRoleAndIsActiveTrue(Role.DOCTOR);
            if (!activeDoctors.isEmpty()) {
                booking.setDoctor(activeDoctors.get(0));
            } else {
                throw new RuntimeException("Không tìm thấy bác sĩ nào khả dụng để tiếp nhận lịch hẹn!");
            }
        }

        booking.setBookingDate(dto.getBookingDate());
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setNote(dto.getNote());

        booking.setIsEmergency(dto.getIsEmergency());
        booking.setStatus("BOOKED");

        // E. Xử lý Pickup
        if (Boolean.TRUE.equals(dto.getIsPickupRequired())) {
            booking.setIsPickupRequired(true);
            booking.setPickupAddress(dto.getPickupAddress());
            booking.setPickupStatus("PENDING");
        } else {
            booking.setIsPickupRequired(false);
            booking.setPickupStatus(null);
        }

        // F. Người tạo
        if (receptionistId != null) {
            booking.setCreatedBy(userRepo.findById(receptionistId).orElse(null));
        }

        // --- NEW LOGIC (Weight & Phone) ---
        // 1. Update Pet Weight
        if (dto.getPetWeight() != null && dto.getPetWeight() > 0) {
            pet.setCurrentWeight(dto.getPetWeight());
            petRepo.save(pet);
        }

        // 2. Handle Contact Phone (Append to Note if different)
        if (dto.getContactPhone() != null && !dto.getContactPhone().trim().isEmpty()) {
            String profilePhone = customer.getPhoneNumber();
            // Normalize for comparison (basic remove spaces)
            String inputPhone = dto.getContactPhone().trim();

            if (profilePhone == null || !profilePhone.replace(" ", "").equals(inputPhone.replace(" ", ""))) {
                String existingNote = booking.getNote();
                String phoneNote = " [Contact Phone: " + inputPhone + "]";
                booking.setNote((existingNote != null ? existingNote : "") + phoneNote);
            }
        }

        booking.setCreatedAt(LocalDateTime.now());

        bookingRepo.save(booking);
    }

    // =========================================================================
    // 2. NGHIỆP VỤ HỦY LỊCH
    // =========================================================================
    public void cancelBooking(Integer bookingId) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Lịch hẹn không tồn tại!"));

        if ("COMPLETED".equals(booking.getStatus())) {
            throw new RuntimeException("Không thể hủy lịch đã hoàn thành!");
        }

        booking.setStatus("CANCELLED");
        if (Boolean.TRUE.equals(booking.getIsPickupRequired())) {
            booking.setPickupStatus("CANCELLED");
        }
        bookingRepo.save(booking);
    }

    // =========================================================================
    // 3. TÌM KIẾM & DANH SÁCH
    // =========================================================================
    public boolean checkAvailability(Integer doctorId, LocalDate date, LocalTime startTime, Integer serviceId) {
        ServiceEntity service = serviceRepo.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        int duration = (service.getDurationMinutes() != null) ? service.getDurationMinutes() : 30;
        LocalTime endTime = startTime.plusMinutes(duration);
        return bookingRepo.existsConflictingBooking(doctorId, date, startTime, endTime);
    }

    public Page<Booking> searchBookings(LocalDate date, String keyword, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize,
                Sort.by(Sort.Direction.DESC, "isEmergency")
                        .and(Sort.by(Sort.Direction.ASC, "startTime")));

        return bookingRepo.searchBookings(date, keyword, pageable);
    }

    // =========================================================================
    // 4. LOGISTICS / PET TAXI
    // =========================================================================
    public List<Booking> getPickupDashboard() {
        return bookingRepo.findAllPickupTasks();
    }

    public List<User> getAvailableDrivers() {
        return bookingRepo.findAvailableDrivers(Arrays.asList(Role.RECEPTIONIST, Role.DOCTOR));
    }

    public void assignDriver(Integer bookingId, Integer staffId) {
        Booking booking = bookingRepo.findById(bookingId).orElseThrow();
        User staff = userRepo.findById(staffId).orElseThrow();
        booking.setPickupStaff(staff);
        booking.setPickupStatus("ASSIGNED");
        bookingRepo.save(booking);
    }

    public void updatePickupStatus(Integer bookingId, String status) {
        Booking booking = bookingRepo.findById(bookingId).orElseThrow();
        booking.setPickupStatus(status);
        bookingRepo.save(booking);
    }

    // =========================================================================
    // 5. TÍNH NĂNG SMART SCHEDULE (GỢI Ý LỊCH)
    // =========================================================================
    public List<Booking> getBookingsByDoctorAndDate(Integer doctorId, LocalDate date) {
        return bookingRepo.findByDoctor_UserIdAndBookingDateOrderByStartTimeAsc(doctorId, date);
    }

    public List<String> getAvailableTimeSlots(Integer doctorId, LocalDate date, Integer durationMinutes) {
        List<String> availableSlots = new ArrayList<>();
        LocalTime workStart = LocalTime.of(8, 0);
        LocalTime workEnd = LocalTime.of(17, 30);
        LocalTime lunchStart = LocalTime.of(12, 0);
        LocalTime lunchEnd = LocalTime.of(13, 30);
        int stepMinutes = 30;

        List<Booking> busyBookings = getBookingsByDoctorAndDate(doctorId, date);
        List<Booking> activeBookings = busyBookings.stream()
                .filter(b -> !b.getStatus().equals("CANCELLED")
                        && !b.getStatus().equals("NO_SHOW")
                        && !b.getStatus().equals("REJECTED"))
                .collect(Collectors.toList());

        LocalTime currentSlot = workStart;

        if (date.equals(LocalDate.now())) {
            LocalTime now = LocalTime.now();
            if (currentSlot.isBefore(now)) {
                int minute = now.getMinute();
                int remainder = minute % stepMinutes;
                int addMinutes = (remainder == 0) ? 0 : (stepMinutes - remainder);
                currentSlot = now.plusMinutes(addMinutes).withSecond(0).withNano(0);
            }
        }

        while (currentSlot.plusMinutes(durationMinutes).isBefore(workEnd)
                || currentSlot.plusMinutes(durationMinutes).equals(workEnd)) {
            LocalTime slotEnd = currentSlot.plusMinutes(durationMinutes);

            if ((currentSlot.isBefore(lunchEnd) && slotEnd.isAfter(lunchStart))) {
                currentSlot = currentSlot.plusMinutes(stepMinutes);
                continue;
            }

            boolean isConflict = false;
            for (Booking b : activeBookings) {
                if (currentSlot.isBefore(b.getEndTime()) && slotEnd.isAfter(b.getStartTime())) {
                    isConflict = true;
                    break;
                }
            }

            if (!isConflict) {
                availableSlots.add(currentSlot.toString());
            }
            currentSlot = currentSlot.plusMinutes(stepMinutes);
        }
        return availableSlots;
    }

    // =========================================================================
    // 6. [QUAN TRỌNG] LẤY CHI TIẾT BOOKING (KÈM FIX LỖI LAZY)
    // =========================================================================
    public Booking getBookingById(Integer id) {
        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn!"));

        // [FIX LỖI LAZY] Ép Hibernate tải dữ liệu Pet của khách hàng ngay lập tức
        if (booking.getCustomer() != null) {
            Hibernate.initialize(booking.getCustomer().getPets());
        }

        return booking;
    }

    // =========================================================================
    // 7. CẬP NHẬT THÔNG TIN (EDIT)
    // =========================================================================
    public void updateBookingInfo(BookingDTO dto) {
        Booking booking = getBookingById(dto.getBookingId());

        // 1. Cập nhật thông tin cơ bản
        booking.setNote(dto.getNote());
        booking.setIsEmergency(dto.getIsEmergency());

        // 2. CẬP NHẬT THÚ CƯNG
        if (dto.getPetId() != null && !booking.getPet().getPetId().equals(dto.getPetId())) {
            Pet newPet = petRepo.findById(dto.getPetId())
                    .orElseThrow(() -> new RuntimeException("Thú cưng không tồn tại!"));
            booking.setPet(newPet);
        }

        // 3. CẬP NHẬT LOGISTICS (CHỈ PICKUP THEO YÊU CẦU MỚI)
        booking.setIsPickupRequired(dto.getIsPickupRequired());
        booking.setPickupAddress(dto.getPickupAddress());

        // Lưu ý: Không update Dropoff ở đây nữa vì đã bỏ khỏi giao diện Edit
        // 4. LOGIC ĐỔI LỊCH (Bác sĩ, Ngày, Giờ, Dịch vụ)
        boolean isTimeChanged = !booking.getBookingDate().equals(dto.getBookingDate())
                || !booking.getStartTime().equals(dto.getStartTime());

        Integer currentDoctorId = (booking.getDoctor() != null) ? booking.getDoctor().getUserId() : null;
        boolean isDoctorChanged = (currentDoctorId == null && dto.getDoctorId() != null) ||
                (currentDoctorId != null && !currentDoctorId.equals(dto.getDoctorId()));

        if (isTimeChanged || isDoctorChanged) {
            // Handle Doctor assignment (nullable)
            User newDoctor = null;
            if (dto.getDoctorId() != null) {
                newDoctor = userRepo.findById(dto.getDoctorId())
                        .orElseThrow(() -> new RuntimeException("Doctor not found"));
            }

            ServiceEntity service = serviceRepo.findById(dto.getServiceId()).orElseThrow();
            int duration = (service.getDurationMinutes() != null) ? service.getDurationMinutes() : 30;
            LocalTime newEndTime = dto.getStartTime().plusMinutes(duration);

            // Conflict Check only if Doctor is assigned and not Emergency
            if (newDoctor != null && !Boolean.TRUE.equals(dto.getIsEmergency())) {
                boolean isConflict = bookingRepo.existsConflictingBookingExcludingId(
                        dto.getDoctorId(),
                        dto.getBookingDate(),
                        dto.getStartTime(),
                        newEndTime,
                        dto.getBookingId());

                if (isConflict) {
                    throw new RuntimeException(
                            "Giờ khám này đã bị trùng với lịch hẹn khác của bác sĩ " + newDoctor.getFullName());
                }
            }

            booking.setDoctor(newDoctor);
            booking.setService(service);
            booking.setBookingDate(dto.getBookingDate());
            booking.setStartTime(dto.getStartTime());
            booking.setEndTime(newEndTime);
        } else if (!booking.getService().getServiceId().equals(dto.getServiceId())) {
            ServiceEntity service = serviceRepo.findById(dto.getServiceId()).orElseThrow();
            booking.setService(service);
            int duration = (service.getDurationMinutes() != null) ? service.getDurationMinutes() : 30;
            booking.setEndTime(booking.getStartTime().plusMinutes(duration));
        }

        bookingRepo.save(booking);
    }
    // Thêm vào trong BookingService.java

    public java.util.Map<String, Object> getDailyStats(LocalDate date) {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("countCheckedIn", bookingRepo.countByBookingDateAndStatus(date, "CHECKED_IN"));
        stats.put("countWaitingPayment", bookingRepo.countByBookingDateAndStatus(date, "WAITING_PAYMENT"));
        stats.put("countCompleted", bookingRepo.countByBookingDateAndStatus(date, "COMPLETED"));
        stats.put("countCancelled", bookingRepo.countByBookingDateAndStatus(date, "CANCELLED"));
        stats.put("futureBookingsCount", bookingRepo.countUpcomingConfirmations());

        // [NEW] Revenue Statistics
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        java.math.BigDecimal cash = paymentRepo.sumRevenueByDateAndMethod(startOfDay, endOfDay, "CASH");
        java.math.BigDecimal momo = paymentRepo.sumRevenueByDateAndMethod(startOfDay, endOfDay, "MOMO");

        stats.put("revenueCash", cash != null ? cash : java.math.BigDecimal.ZERO);
        stats.put("revenueMomo", momo != null ? momo : java.math.BigDecimal.ZERO);

        java.math.BigDecimal total = ((cash != null ? cash : java.math.BigDecimal.ZERO)
                .add(momo != null ? momo : java.math.BigDecimal.ZERO));
        stats.put("revenueTotal", total);

        return stats;
    }
}
