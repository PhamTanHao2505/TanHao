package com.yourcompany.carrental.repository;

import com.yourcompany.carrental.model.Car;
import com.yourcompany.carrental.model.CarStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    // Lấy danh sách xe theo trạng thái (cần cho CarService)
    List<Car> findByStatus(CarStatus status);

    // Tìm xe theo biển số (cần cho logic kiểm tra trùng lặp)
    Optional<Car> findByLicensePlate(String licensePlate);
}