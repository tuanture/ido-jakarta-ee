package ru.ido.web;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.json.bind.JsonbBuilder;
import ru.ido.model.*;
import ru.ido.service.*;
import java.util.*;

@Named
@RequestScoped
public class Admin {
    @EJB private DataService data;
    @EJB private OrderService orders;

    private static final Map<String, Class<? extends BaseEntity>> TYPES = Map.of(
        "program", Program.class, "group", StudyGroup.class, "student", Student.class,
        "enrollment", Enrollment.class, "contract", Contract.class, "order", EducationOrder.class,
        "item", OrderItem.class, "document", EducationDocument.class);

    private String operation, section, payload, error;
    private Long savedId;

    public String getSnapshot() throws Exception {
        Map<String, Object> result = new HashMap<>();
        TYPES.forEach((key, type) -> result.put(key, data.list(type)));
        try (var json = JsonbBuilder.create()) {
            return json.toJson(result);
        }
    }

    public void execute() {
        var type = TYPES.get(section);
        if (type == null) {
            error = "Неизвестный раздел.";
            return;
        }
        try (var json = JsonbBuilder.create()) {
            switch (operation) {
                case "save" -> {
                    BaseEntity entity = json.fromJson(payload, type);
                    savedId = data.save(entity).getId();
                }
                case "delete" -> data.delete(type, Long.valueOf(payload));
                case "post" -> orders.post(Long.valueOf(payload));
                default -> error = "Неизвестная операция.";
            }
        } catch (BusinessException ex) {
            error = ex.getMessage();
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(
                    java.util.logging.Level.WARNING, "Admin action failed", ex);
            error = "Не удалось выполнить операцию. Проверьте поля и связанные записи.";
        }
    }

    public String getOperation() { return operation; }
    public void setOperation(String value) { operation = value; }
    public String getSection() { return section; }
    public void setSection(String value) { section = value; }
    public String getPayload() { return payload; }
    public void setPayload(String value) { payload = value; }
    public String getError() { return error; }
    public Long getSavedId() { return savedId; }
}
