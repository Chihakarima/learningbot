package serviceformations.apichatbot.services;

import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentRequest;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentResponse;

import java.util.List;

public interface IEnrollmentService {

    List<EnrollmentResponse> findAll();

    EnrollmentResponse findById(Long id);

    List<EnrollmentResponse> findByUser(Long userId);

    EnrollmentResponse enroll(EnrollmentRequest request);

    EnrollmentResponse updateProgress(Long id, double progress);

    void delete(Long id);
}
