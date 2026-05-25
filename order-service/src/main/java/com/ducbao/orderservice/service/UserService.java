package com.ducbao.orderservice.service;

import com.ducbao.orderservice.dto.request.BatchInsertCompanyRequest;
import com.ducbao.orderservice.dto.request.BatchInsertCustomerTypeRequest;
import com.ducbao.orderservice.dto.request.BatchInsertUserRequest;
import com.ducbao.orderservice.dto.response.AssignUserLinksResponse;
import com.ducbao.orderservice.dto.response.BatchInsertReferenceResponse;
import com.ducbao.orderservice.dto.response.BatchInsertUserResponse;
import com.ducbao.orderservice.dto.response.UserSummaryResponse;

import java.util.List;

public interface UserService {
    BatchInsertUserResponse insertUsersInBatch(BatchInsertUserRequest request);

    BatchInsertReferenceResponse insertCustomerTypesInBatch(BatchInsertCustomerTypeRequest request);

    BatchInsertReferenceResponse insertCompaniesInBatch(BatchInsertCompanyRequest request);

    List<UserSummaryResponse> listUsers();

    AssignUserLinksResponse autoAssignUserLinks();
}
