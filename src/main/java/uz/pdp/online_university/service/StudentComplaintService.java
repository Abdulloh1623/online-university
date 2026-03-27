package uz.pdp.online_university.service;

import org.springframework.data.domain.Pageable;
import uz.pdp.online_university.dto.request.CreateComplaintRequest;
import uz.pdp.online_university.dto.request.UpdateComplaintStatusRequest;
import uz.pdp.online_university.dto.response.ComplaintDto;
import uz.pdp.online_university.dto.response.PagedResponse;
import uz.pdp.online_university.entity.User;

public interface StudentComplaintService {

    ComplaintDto createComplaint(CreateComplaintRequest request, User student);

    PagedResponse<ComplaintDto> getMyComplaints(User student, Pageable pageable);

    PagedResponse<ComplaintDto> getAllComplaints(Pageable pageable);

    ComplaintDto updateComplaintStatus(Long id, UpdateComplaintStatusRequest request, User reviewer);
}
