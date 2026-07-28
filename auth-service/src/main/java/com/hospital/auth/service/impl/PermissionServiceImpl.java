package com.hospital.auth.service.impl;

import com.hospital.auth.dto.request.CreatePermissionRequest;
import com.hospital.auth.dto.request.UpdatePermissionRequest;
import com.hospital.auth.dto.response.PermissionResponse;
import com.hospital.auth.entity.Permission;
import com.hospital.auth.exception.DuplicateResourceException;
import com.hospital.auth.exception.ResourceNotFoundException;
import com.hospital.auth.mapper.PermissionMapper;
import com.hospital.auth.repository.PermissionRepository;
import com.hospital.auth.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Override
    @Transactional
    public PermissionResponse create(CreatePermissionRequest request) {
        if (permissionRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Permission already exists: " + request.getName());
        }
        Permission permission = Permission.builder()
                .name(request.getName())
                .permissionType(request.getPermissionType())
                .build();
        return permissionMapper.toResponse(permissionRepository.save(permission));
    }

    @Override
    @Transactional
    public PermissionResponse update(UUID id, UpdatePermissionRequest request) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found: " + id));
        if (request.getName() != null && !request.getName().isBlank()) {
            permission.setName(request.getName());
        }
        return permissionMapper.toResponse(permissionRepository.save(permission));
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponse getById(UUID id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found: " + id));
        return permissionMapper.toResponse(permission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getAll() {
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!permissionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Permission not found: " + id);
        }
        permissionRepository.deleteById(id);
    }
}