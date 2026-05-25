package com.ducbao.orderservice.controller;

import com.ducbao.common.api.ApiResponse;
import com.ducbao.common.api.ApiResponses;
import com.ducbao.orderservice.dto.request.BatchInsertCompanyRequest;
import com.ducbao.orderservice.dto.request.BatchInsertCustomerTypeRequest;
import com.ducbao.orderservice.dto.request.BatchInsertUserRequest;
import com.ducbao.orderservice.dto.response.AssignUserLinksResponse;
import com.ducbao.orderservice.dto.response.BatchInsertReferenceResponse;
import com.ducbao.orderservice.dto.response.BatchInsertUserResponse;
import com.ducbao.orderservice.dto.response.UserSummaryResponse;
import com.ducbao.orderservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<BatchInsertUserResponse>> batchInsertUsers(
            @RequestBody @Valid BatchInsertUserRequest request
    ) {
        ApiResponse<BatchInsertUserResponse> response = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.CREATED.name(), userService.insertUsersInBatch(request)
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/customer-types/batch")
    public ResponseEntity<ApiResponse<BatchInsertReferenceResponse>> batchInsertCustomerTypes(
            @RequestBody @Valid BatchInsertCustomerTypeRequest request
    ) {
        ApiResponse<BatchInsertReferenceResponse> response = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.CREATED.name(), userService.insertCustomerTypesInBatch(request)
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/companies/batch")
    public ResponseEntity<ApiResponse<BatchInsertReferenceResponse>> batchInsertCompanies(
            @RequestBody @Valid BatchInsertCompanyRequest request
    ) {
        ApiResponse<BatchInsertReferenceResponse> response = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.CREATED.name(), userService.insertCompaniesInBatch(request)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserSummaryResponse>>> listUsers() {
        ApiResponse<List<UserSummaryResponse>> response = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.OK.name(), userService.listUsers()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/assign-links/auto")
    public ResponseEntity<ApiResponse<AssignUserLinksResponse>> autoAssignUserLinks() {
        ApiResponse<AssignUserLinksResponse> response = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.OK.name(), userService.autoAssignUserLinks()
        );
        return ResponseEntity.ok(response);
    }
}
