package com.papertrail.service;

import com.papertrail.dto.CogneeDataset;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class DatasetAccessService {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$",
            Pattern.CASE_INSENSITIVE);

    private final CogneeService cogneeService;
    private final UserContext userContext;

    public DatasetAccessService(CogneeService cogneeService, UserContext userContext) {
        this.cogneeService = cogneeService;
        this.userContext = userContext;
    }

    public CogneeDataset requireOwnedDataset(String workplaceRef) {
        UUID userId = userContext.requireUserId();
        String userPrefix = CogneeService.userPrefix(userId);

        if (workplaceRef != null && workplaceRef.startsWith("u_") && !workplaceRef.startsWith(userPrefix)) {
            throw new IllegalArgumentException("Workplace not found");
        }

        CogneeDataset owned = cogneeService.listDatasets().stream()
                .filter(d -> workplaceRef.equals(d.id()) || workplaceRef.equals(d.name()))
                .findFirst()
                .orElse(null);

        if (owned == null && isUuid(workplaceRef)) {
            throw new IllegalArgumentException("Workplace not found");
        }

        return owned;
    }

    public String resolveDatasetName(String workplaceRef) {
        CogneeDataset owned = cogneeService.listDatasets().stream()
                .filter(d -> workplaceRef.equals(d.id()) || workplaceRef.equals(d.name()))
                .findFirst()
                .orElse(null);

        if (owned != null && owned.name() != null) {
            return owned.name();
        }

        UUID userId = userContext.requireUserId();
        String userPrefix = CogneeService.userPrefix(userId);

        if (workplaceRef != null && workplaceRef.startsWith("u_") && !workplaceRef.startsWith(userPrefix)) {
            throw new IllegalArgumentException("Workplace not found");
        }

        if (isUuid(workplaceRef)) {
            throw new IllegalArgumentException("Workplace not found");
        }

        return CogneeService.toDatasetName(userId, workplaceRef);
    }

    public void requireOwnedDatasetOrThrow(String workplaceRef) {
        if (requireOwnedDataset(workplaceRef) == null) {
            throw new IllegalArgumentException("Workplace not found");
        }
    }

    private boolean isUuid(String value) {
        return value != null && UUID_PATTERN.matcher(value).matches();
    }
}
