package com.papertrail.service;

import com.papertrail.dto.CogneeDataset;
import com.papertrail.model.Workplace;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkplaceService {

    private final CogneeService cogneeService;

    public WorkplaceService(CogneeService cogneeService) {
        this.cogneeService = cogneeService;
    }

    public Workplace create(String name) {
        String datasetName = CogneeService.toDatasetName(name);
        cogneeService.remember("Workplace memory initialized for: " + name, datasetName);

        CogneeDataset created = cogneeService.listDatasets().stream()
                .filter(d -> datasetName.equals(d.name()))
                .findFirst()
                .orElse(new CogneeDataset(datasetName, datasetName));

        return Workplace.fromDataset(created.id(), created.name());
    }

    public List<Workplace> list() {
        return cogneeService.listDatasets().stream()
                .filter(d -> d.name() != null && d.name().startsWith("workplace_"))
                .map(d -> Workplace.fromDataset(d.id(), d.name()))
                .toList();
    }

    public void forget(String workplaceId) {
        CogneeDataset dataset = cogneeService.listDatasets().stream()
                .filter(d -> workplaceId.equals(d.id()) || workplaceId.equals(d.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Workplace not found: " + workplaceId));
        cogneeService.forgetDataset(dataset.id());
    }

    public void forgetAll() {
        cogneeService.forgetAll();
    }
}
