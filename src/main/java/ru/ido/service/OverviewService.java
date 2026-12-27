package ru.ido.service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import ru.ido.model.*;

@Stateless
public class OverviewService {
    @PersistenceContext(unitName = "idoPU")
    private EntityManager em;

    public List<Program> programs() {
        return em.createQuery("select p from Program p order by p.id", Program.class)
                 .getResultList();
    }

    public List<EducationDocument> issuedDocuments() {
        return em.createQuery("""
            select d from EducationDocument d
            where d.orderItem.order.posted = true and d.orderItem.order.kind = :kind
            order by d.issuedOn desc, d.registrationNumber
            """, EducationDocument.class)
            .setParameter("kind", OrderKind.ISSUE)
            .getResultList();
    }

    public long contractCount() {
        return em.createQuery("select count(c) from Contract c", Long.class).getSingleResult();
    }
}
