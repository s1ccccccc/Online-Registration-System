package com.onlineregistrationsystem.mapper;

import com.onlineregistrationsystem.entity.Patient;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PatientMapper {
    @Select("select id, user_id, name, id_card_no, phone, created_at from patients where user_id = #{userId} order by created_at desc")
    List<Patient> findByUserId(Long userId);

    @Select("select id, user_id, name, id_card_no, phone, created_at from patients where id = #{id} and user_id = #{userId}")
    Patient findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Insert("insert into patients(user_id, name, id_card_no, phone, created_at) values(#{userId}, #{name}, #{idCardNo}, #{phone}, current_timestamp)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Patient patient);
}
