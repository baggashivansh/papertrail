package com.papertrail.service;

import com.papertrail.dto.CogneeDataset;
import com.papertrail.model.Workplace;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkplaceService {

    private final CogneeService cogneeService;
    private final UserContext userContext;
    private final DatasetAccessService datasetAccess;

    public WorkplaceService(
            CogneeService cogneeService,
            UserContext userContext,
            DatasetAccessService datasetAccess) {
        this.cogneeService = cogneeService;
        this.userContext = userContext;
        this.datasetAccess = datasetAccess;
    }

    public Workplace create(String name) {
        String datasetName = CogneeService.toDatasetName(userContext.requireUserId(), name);
        cogneeService.remember("Workplace memory initialized for: " + name, datasetName);

        CogneeDataset created = cogneeService.listDatasets().stream()
                .filter(d -> datasetName.equals(d.name()))
                .findFirst()
                .orElse(new CogneeDataset(datasetName, datasetName));

        return Workplace.fromDataset(created.id(), created.name());
    }

    public List<Workplace> list() {
        return cogneeService.listDatasets().stream()
                .map(d -> Workplace.fromDataset(d.id(), d.name()))
                .toList();
    }

    public void forget(String workplaceId) {
        CogneeDataset dataset = datasetAccess.requireOwnedDataset(workplaceId);
        if (dataset == null) {
            throw new IllegalArgumentException("Workplace not found");
        }
        cogneeService.forgetDataset(dataset.id());
    }

    public void forgetAll() {
        cogneeService.forgetAllForUser();
    }
}
