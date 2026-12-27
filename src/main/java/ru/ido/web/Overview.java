package ru.ido.web;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.List;
import ru.ido.model.*;
import ru.ido.service.OverviewService;

@Named
@RequestScoped
public class Overview {
    @EJB
    private OverviewService service;
    private List<Program> programs;
    private List<EducationDocument> documents;
    private long contractCount;

    @PostConstruct
    public void load() {
        programs = service.programs();
        documents = service.issuedDocuments();
        contractCount = service.contractCount();
    }

    public List<Program> getPrograms() { return programs; }
    public List<EducationDocument> getDocuments() { return documents; }
    public long getContractCount() { return contractCount; }
}
