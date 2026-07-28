package com.hospital.auth.service;

import com.hospital.auth.dto.request.CreatePermissionRequest;
import com.hospital.auth.dto.request.UpdatePermissionRequest;
import com.hospital.auth.dto.response.PermissionResponse;

import java.util.List;
import java.util.UUID;

public interface PermissionService {

    PermissionResponse create(CreatePermissionRequest request);

    PermissionResponse update(UUID id, UpdatePermissionRequest request);

    PermissionResponse getById(UUID id);

    List<PermissionResponse> getAll();

    void delete(UUID id);
}