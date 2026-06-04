package com.onlineregistrationsystem.mapper;

import com.onlineregistrationsystem.dto.AppointmentResponse;
import com.onlineregistrationsystem.entity.Appointment;
import com.onlineregistrationsystem.entity.AppointmentStatus;
import com.onlineregistrationsystem.entity.ScheduleSlot;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AppointmentMapper {
    @Select("select id, doctor_id, work_date, period, total_quota, available_quota, status, version from schedule_slots where id = #{id} for update")
    ScheduleSlot lockScheduleSlot(Long id);

    @Update("update schedule_slots set available_quota = #{availableQuota}, status = #{status}, version = coalesce(version, 0) + 1 where id = #{id}")
    int updateScheduleSlot(ScheduleSlot slot);

    @Select("""
        select count(*) > 0
        from appointments
        where patient_id = #{patientId}
          and department_id = #{departmentId}
          and visit_date = #{visitDate}
          and status = 'PENDING'
        """)
    boolean existsActiveDuplicate(@Param("patientId") Long patientId, @Param("departmentId") Long departmentId, @Param("visitDate") LocalDate visitDate);

    @Insert("""
        insert into appointments(
            appointment_no, user_id, patient_id, department_id, doctor_id, schedule_slot_id,
            visit_date, period, status, created_at
        ) values(
            #{appointmentNo}, #{userId}, #{patientId}, #{departmentId}, #{doctorId}, #{scheduleSlotId},
            #{visitDate}, #{period}, #{status}, current_timestamp
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Appointment appointment);

    @Select("""
        select id, appointment_no, user_id, patient_id, department_id, doctor_id, schedule_slot_id,
               visit_date, period, status, created_at, cancelled_at
        from appointments
        where id = #{id} and user_id = #{userId}
        """)
    Appointment findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("update appointments set status = #{status}, cancelled_at = #{cancelledAt} where id = #{id} and user_id = #{userId}")
    int updateStatus(@Param("id") Long id, @Param("userId") Long userId, @Param("status") AppointmentStatus status, @Param("cancelledAt") LocalDateTime cancelledAt);

    @Select("""
        select a.id,
               a.appointment_no as appointmentNo,
               a.patient_id as patientId,
               p.name as patientName,
               a.department_id as departmentId,
               dep.name as departmentName,
               a.doctor_id as doctorId,
               d.name as doctorName,
               d.title as doctorTitle,
               a.schedule_slot_id as scheduleSlotId,
               a.visit_date as visitDate,
               a.period,
               case a.period when 'AM' then '上午' else '下午' end as periodLabel,
               a.status,
               case a.status when 'PENDING' then '待就诊' when 'CANCELLED' then '已取消' else '已完成' end as statusLabel,
               a.created_at as createdAt,
               a.cancelled_at as cancelledAt,
               case when a.status = 'PENDING' and timestampdiff(minute, a.created_at, current_timestamp) <= 30 then true else false end as cancellable
        from appointments a
        join patients p on p.id = a.patient_id
        join departments dep on dep.id = a.department_id
        join doctors d on d.id = a.doctor_id
        where a.user_id = #{userId}
        order by a.created_at desc
        """)
    List<AppointmentResponse> findDetailsByUserId(Long userId);

    @Select("""
        select a.id,
               a.appointment_no as appointmentNo,
               a.patient_id as patientId,
               p.name as patientName,
               a.department_id as departmentId,
               dep.name as departmentName,
               a.doctor_id as doctorId,
               d.name as doctorName,
               d.title as doctorTitle,
               a.schedule_slot_id as scheduleSlotId,
               a.visit_date as visitDate,
               a.period,
               case a.period when 'AM' then '上午' else '下午' end as periodLabel,
               a.status,
               case a.status when 'PENDING' then '待就诊' when 'CANCELLED' then '已取消' else '已完成' end as statusLabel,
               a.created_at as createdAt,
               a.cancelled_at as cancelledAt,
               case when a.status = 'PENDING' and timestampdiff(minute, a.created_at, current_timestamp) <= 30 then true else false end as cancellable
        from appointments a
        join patients p on p.id = a.patient_id
        join departments dep on dep.id = a.department_id
        join doctors d on d.id = a.doctor_id
        where a.id = #{id} and a.user_id = #{userId}
        """)
    AppointmentResponse findDetailByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
