package com.ducbao.orderservice.service.impl;

import com.ducbao.orderservice.dto.request.BatchInsertCompanyRequest;
import com.ducbao.orderservice.dto.request.BatchInsertCustomerTypeRequest;
import com.ducbao.orderservice.dto.request.BatchInsertUserRequest;
import com.ducbao.orderservice.dto.response.AssignUserLinksResponse;
import com.ducbao.orderservice.dto.response.BatchInsertReferenceResponse;
import com.ducbao.orderservice.dto.response.BatchInsertUserResponse;
import com.ducbao.orderservice.dto.response.UserSummaryResponse;
import com.ducbao.orderservice.entity.User;
import com.ducbao.orderservice.repository.UserRepository;
import com.ducbao.orderservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private static final String BATCH_INSERT_USERS_SQL = """
            INSERT INTO users (id, username, full_name, email)
            VALUES (?, ?, ?, ?)
            """;
    private static final String BATCH_INSERT_CUSTOMER_TYPES_SQL = """
            INSERT INTO customer_types (id, code, name)
            VALUES (?, ?, ?)
            """;
    private static final String BATCH_INSERT_COMPANIES_SQL = """
            INSERT INTO companies (id, code, name)
            VALUES (?, ?, ?)
            """;
    private static final String BATCH_UPDATE_USER_LINKS_SQL = """
            UPDATE users
            SET customer_type_id = ?, company_id = ?
            WHERE id = ? AND is_deleted = 0
            """;

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchInsertUserResponse insertUsersInBatch(BatchInsertUserRequest request) {
        int totalUsers = request == null || request.getTotalUsers() == null ? 10000 : request.getTotalUsers();
        int requestedBatchSize = request == null || request.getBatchSize() == null ? 1000 : request.getBatchSize();
        int batchSize = Math.min(requestedBatchSize, totalUsers);

        long start = System.currentTimeMillis();
        int inserted = 0;

        while (inserted < totalUsers) {
            int currentBatch = Math.min(batchSize, totalUsers - inserted);
            List<Object[]> args = new ArrayList<>(currentBatch);

            for (int i = 0; i < currentBatch; i++) {
                int sequence = inserted + i + 1;
                String username = "bulk.user." + sequence + "." + UUID.randomUUID().toString().substring(0, 8);
                args.add(new Object[]{
                        UUID.randomUUID().toString(),
                        username,
                        "Bulk User " + sequence,
                        username + "@example.com"
                });
            }

            jdbcTemplate.batchUpdate(BATCH_INSERT_USERS_SQL, args);
            inserted += currentBatch;
        }

        return BatchInsertUserResponse.builder()
                .requested(totalUsers)
                .inserted(inserted)
                .batchSize(batchSize)
                .durationMs(System.currentTimeMillis() - start)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchInsertReferenceResponse insertCustomerTypesInBatch(BatchInsertCustomerTypeRequest request) {
        int totalRecords = request == null || request.getTotalCustomerTypes() == null ? 1000 : request.getTotalCustomerTypes();
        int requestedBatchSize = request == null || request.getBatchSize() == null ? 500 : request.getBatchSize();
        int batchSize = Math.min(requestedBatchSize, totalRecords);

        long start = System.currentTimeMillis();
        int inserted = 0;

        while (inserted < totalRecords) {
            int currentBatch = Math.min(batchSize, totalRecords - inserted);
            List<Object[]> args = new ArrayList<>(currentBatch);

            for (int i = 0; i < currentBatch; i++) {
                int sequence = inserted + i + 1;
                String code = "customer-type-" + sequence + "-" + UUID.randomUUID().toString().substring(0, 6);
                args.add(new Object[]{
                        UUID.randomUUID().toString(),
                        code,
                        "Customer Type " + sequence
                });
            }

            jdbcTemplate.batchUpdate(BATCH_INSERT_CUSTOMER_TYPES_SQL, args);
            inserted += currentBatch;
        }

        return BatchInsertReferenceResponse.builder()
                .requested(totalRecords)
                .inserted(inserted)
                .batchSize(batchSize)
                .durationMs(System.currentTimeMillis() - start)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchInsertReferenceResponse insertCompaniesInBatch(BatchInsertCompanyRequest request) {
        int totalRecords = request == null || request.getTotalCompanies() == null ? 1000 : request.getTotalCompanies();
        int requestedBatchSize = request == null || request.getBatchSize() == null ? 500 : request.getBatchSize();
        int batchSize = Math.min(requestedBatchSize, totalRecords);

        long start = System.currentTimeMillis();
        int inserted = 0;

        while (inserted < totalRecords) {
            int currentBatch = Math.min(batchSize, totalRecords - inserted);
            List<Object[]> args = new ArrayList<>(currentBatch);

            for (int i = 0; i < currentBatch; i++) {
                int sequence = inserted + i + 1;
                String code = "company-" + sequence + "-" + UUID.randomUUID().toString().substring(0, 6);
                args.add(new Object[]{
                        UUID.randomUUID().toString(),
                        code,
                        "Company " + sequence
                });
            }

            jdbcTemplate.batchUpdate(BATCH_INSERT_COMPANIES_SQL, args);
            inserted += currentBatch;
        }

        return BatchInsertReferenceResponse.builder()
                .requested(totalRecords)
                .inserted(inserted)
                .batchSize(batchSize)
                .durationMs(System.currentTimeMillis() - start)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSummaryResponse> listUsers() {
        return userRepository.findByDeletedFalse().stream()
                .map(this::toUserSummary)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssignUserLinksResponse autoAssignUserLinks() {
        List<User> users = userRepository.findByDeletedFalse();
        List<String> customerTypeIds = jdbcTemplate.queryForList(
                "SELECT id FROM customer_types WHERE is_deleted = 0",
                String.class
        );
        List<String> companyIds = jdbcTemplate.queryForList(
                "SELECT id FROM companies WHERE is_deleted = 0",
                String.class
        );
        long start = System.currentTimeMillis();

        if (customerTypeIds.isEmpty() || companyIds.isEmpty()) {
            throw new IllegalStateException("Khong co du lieu company hoac customer_type de assign");
        }

        if (users.isEmpty()) {
            return AssignUserLinksResponse.builder()
                    .totalUsers(0)
                    .updatedUsers(0)
                    .customerTypePoolSize(customerTypeIds.size())
                    .companyPoolSize(companyIds.size())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
        }

        List<Object[]> args = new ArrayList<>(users.size());
        for (User user : users) {
            String customerTypeId = customerTypeIds.get(ThreadLocalRandom.current().nextInt(customerTypeIds.size()));
            String companyId = companyIds.get(ThreadLocalRandom.current().nextInt(companyIds.size()));
            args.add(new Object[]{customerTypeId, companyId, user.getId()});
        }

        int[] updateResults = jdbcTemplate.batchUpdate(BATCH_UPDATE_USER_LINKS_SQL, args);
        int updatedUsers = 0;
        for (int result : updateResults) {
            if (result > 0) {
                updatedUsers++;
            }
        }

        return AssignUserLinksResponse.builder()
                .totalUsers(users.size())
                .updatedUsers(updatedUsers)
                .customerTypePoolSize(customerTypeIds.size())
                .companyPoolSize(companyIds.size())
                .durationMs(System.currentTimeMillis() - start)
                .build();
    }

    private UserSummaryResponse toUserSummary(User user) {
        return UserSummaryResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .customerTypeId(user.getCustomerTypeId())
                .companyId(user.getCompanyId())
                .build();
    }
}
