package com.hospital.auth.service;

import com.hospital.auth.dto.request.CreateRoleRequest;
import com.hospital.auth.dto.request.UpdateRoleRequest;
import com.hospital.auth.dto.response.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface RoleService {

    RoleResponse create(CreateRoleRequest request);

    RoleResponse update(UUID id, UpdateRoleRequest request);

    RoleResponse getById(UUID id);

    List<RoleResponse> getAll();

    void delete(UUID id);
}