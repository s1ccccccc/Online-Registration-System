package com.onlineregistrationsystem.mapper;

import com.onlineregistrationsystem.entity.Department;
import com.onlineregistrationsystem.entity.Doctor;
import com.onlineregistrationsystem.entity.ScheduleSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CatalogMapper {
    @Select("select id, name, description, sort_order from departments order by sort_order asc, id asc")
    List<Department> findDepartments();

    @Select("select id, name, description, sort_order from departments where id = #{id}")
    Department findDepartmentById(Long id);

    @Select("select count(*) > 0 from departments where id = #{id}")
    boolean departmentExists(Long id);

    @Select("select id, department_id, name, title, specialty, profile from doctors where department_id = #{departmentId} order by id asc")
    List<Doctor> findDoctorsByDepartmentId(Long departmentId);

    @Select("select id, department_id, name, title, specialty, profile from doctors where id = #{id}")
    Doctor findDoctorById(Long id);

    @Select("select count(*) > 0 from doctors where id = #{id}")
    boolean doctorExists(Long id);

    @Select("""
        select id, doctor_id, work_date, period, total_quota, available_quota, status, version
        from schedule_slots
        where doctor_id = #{doctorId} and work_date between #{start} and #{end}
        order by work_date asc, period asc
        """)
    List<ScheduleSlot> findDoctorSlots(@Param("doctorId") Long doctorId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
