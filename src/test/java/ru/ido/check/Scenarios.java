package ru.ido.check;

import jakarta.ejb.*;
import jakarta.annotation.Resource;
import java.time.LocalDate;
import ru.ido.model.*;
import ru.ido.service.*;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class Scenarios {
    @EJB private DataService data;
    @EJB private OrderService orders;
    @Resource private SessionContext context;

    private EducationOrder draft(OrderKind kind, long group) {
        var o = new EducationOrder();
        o.setIssuedOn(LocalDate.now());
        o.setGroup(data.find(StudyGroup.class, group));
        o.setKind(kind);
        o.setNumber("TEST-" + kind);
        return data.save(o);
    }

    private OrderItem line(EducationOrder o, long enrollment, boolean dates) {
        var i = new OrderItem();
        i.setOrder(o);
        i.setEnrollment(data.find(Enrollment.class, enrollment));
        if (dates) {
            i.setLeaveStart(LocalDate.now());
            i.setLeaveEnd(LocalDate.now().plusDays(5));
        }
        if (o.getKind() == OrderKind.RETURN) i.setReturnDate(LocalDate.now().plusDays(2));
        return data.save(i);
    }

    public void success() {

        var student = new Student();
        student.setFullName("TEST");
        student.setBirthDate(LocalDate.of(1999, 1, 1));
        var id = data.save(student).getId();
        student.setId(id);
        student.setFullName("TEST edited");
        data.save(student);
        if (!data.find(Student.class, id).getFullName().equals("TEST edited")) throw new AssertionError();
        data.delete(Student.class, id);
        for (OrderKind kind : new OrderKind[]{OrderKind.ADMIT, OrderKind.LEAVE,
                OrderKind.RETURN, OrderKind.ISSUE, OrderKind.EXPEL}) {
            var o = draft(kind, 2);
            var i = line(o, 3, kind == OrderKind.LEAVE);
            if (kind == OrderKind.ISSUE) {
                var d = new EducationDocument();
                d.setOrderItem(i);
                d.setKind("TEST");
                d.setRegistrationNumber("TEST-001");
                d.setNumber("001");
                d.setIssuedOn(LocalDate.now());
                data.save(d);
            }
            orders.post(o.getId());
            if (!o.isPosted()) throw new AssertionError();
        }
        if (data.find(Enrollment.class, 3L).getStatus() != EnrollmentStatus.EXPELLED)
            throw new AssertionError();
        context.setRollbackOnly();
    }

    public void invalidLeave() {
        var o = draft(OrderKind.LEAVE, 1);
        line(o, 1, true);
        line(o, 2, false);
        orders.post(o.getId());
        context.setRollbackOnly();
    }

    public void repeat() { orders.post(1L); context.setRollbackOnly(); }

    public void full() {
        var group = data.find(StudyGroup.class, 1L);
        group.setCapacity(2);
        group = data.save(group);
        if (group.getCapacity() != 2) throw new IllegalStateException("Capacity " + group.getCapacity());
        if (data.occupied(group) != 2) throw new IllegalStateException("Occupied " + data.occupied(group));
        var e = new Enrollment();
        e.setStudent(data.find(Student.class, 3L));
        e.setGroup(group);
        e.setEnrolledOn(LocalDate.now());
        var pending = data.save(e);
        var o = draft(OrderKind.ADMIT, 1);
        line(o, pending.getId(), false);
        orders.post(o.getId());
        context.setRollbackOnly();
    }

    public void duplicate() {
        var e = new Enrollment();
        e.setStudent(data.find(Student.class, 1L));
        e.setGroup(data.find(StudyGroup.class, 1L));
        e.setEnrolledOn(LocalDate.now());
        data.save(e);
        context.setRollbackOnly();
    }
}
