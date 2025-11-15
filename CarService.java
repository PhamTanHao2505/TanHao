package com.yourcompany.carrental.service;

import com.yourcompany.carrental.model.Car;
import com.yourcompany.carrental.model.CarStatus;
import com.yourcompany.carrental.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarService {

    private final CarRepository carRepository;

    @Autowired
    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // --- Lấy tất cả danh sách (theo yêu cầu) ---

    /**
     * Lấy TẤT CẢ các xe trong hệ thống (bao gồm cả ACTIVE và INACTIVE).
     */
    public List<Car> findAllCars() {
        return carRepository.findAll();
    }
    
    /**
     * Lấy danh sách xe đang SẴN SÀNG cho thuê (ACTIVE).
     */
    public List<Car> findAllActiveCars() {
        return carRepository.findByStatus(CarStatus.ACTIVE);
    }
    
    // --- CRUD cơ bản ---

    public Car findCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new CarNotFoundException("Không tìm thấy xe với ID: " + id));
    }

    @Transactional
    public Car createOrUpdateCar(Car car) {
        if (car.getLicensePlate() == null || car.getLicensePlate().isEmpty()) {
             throw new IllegalArgumentException("Biển số xe không được để trống.");
        }
        
        // Logic: nếu là thêm mới, kiểm tra trùng lặp biển số
        if (car.getId() == null) {
            carRepository.findByLicensePlate(car.getLicensePlate()).ifPresent(c -> {
                throw new DuplicateCarException("Biển số xe đã tồn tại: " + c.getLicensePlate());
            });
            car.setStatus(CarStatus.ACTIVE);
        }
        
        return carRepository.save(car);
    }

    // --- LOGIC NGHIỆP VỤ XÓA XE (Quan trọng) ---

    /**
     * Xử lý xóa xe theo logic:
     * - Nếu xe CHƯA TỪNG được thuê: Xóa vật lý (DELETE).
     * - Nếu xe ĐÃ TỪNG được thuê: Đổi Status thành INACTIVE.
     * @param carId ID của xe
     */
    @Transactional
    public void deleteCar(Long carId) {
        Car car = findCarById(carId);

        // Kiểm tra lịch sử thuê xe
        if (car.getRentalHistory().isEmpty()) {
            // Trường hợp 1: Chưa từng được thuê -> Xóa vật lý
            carRepository.delete(car);
            // Có thể thêm logic xóa các thông tin liên quan khác (ví dụ: Manufacturer nếu không dùng chung)
            System.out.println("[CarService] Xe ID " + carId + " đã được xóa vật lý.");
        } else {
            // Trường hợp 2: Đã từng được thuê -> Đổi trạng thái
            if (car.getStatus() != CarStatus.INACTIVE) {
                car.setStatus(CarStatus.INACTIVE);
                carRepository.save(car);
                System.out.println("[CarService] Xe ID " + carId + " chuyển sang INACTIVE do có lịch sử thuê.");
            } else {
                 System.out.println("[CarService] Xe ID " + carId + " đã ở trạng thái INACTIVE.");
            }
        }
    }
    
    // --- Lớp Exception tùy chỉnh ---

    public static class CarNotFoundException extends RuntimeException {
        public CarNotFoundException(String message) {
            super(message);
        }
    }
    
    public static class DuplicateCarException extends RuntimeException {
        public DuplicateCarException(String message) {
            super(message);
        }
    }
}