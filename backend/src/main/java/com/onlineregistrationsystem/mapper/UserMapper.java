package com.onlineregistrationsystem.mapper;

import com.onlineregistrationsystem.entity.AuthSession;
import com.onlineregistrationsystem.entity.UserAccount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("select count(*) > 0 from users where phone = #{phone}")
    boolean existsByPhone(String phone);

    @Select("select count(*) > 0 from users where email = #{email}")
    boolean existsByEmail(String email);

    @Select("select id, phone, email, password_hash, created_at from users where phone = #{phone}")
    UserAccount findByPhone(String phone);

    @Select("select id, phone, email, password_hash, created_at from users where email = #{email}")
    UserAccount findByEmail(String email);

    @Select("select id, phone, email, password_hash, created_at from users where id = #{id}")
    UserAccount findById(Long id);

    @Insert("insert into users(phone, email, password_hash, created_at) values(#{phone}, #{email}, #{passwordHash}, current_timestamp)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount user);

    @Insert("insert into auth_sessions(token, user_id, expires_at, created_at) values(#{token}, #{userId}, #{expiresAt}, current_timestamp)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertSession(AuthSession session);

    @Select("select id, token, user_id, expires_at, created_at from auth_sessions where token = #{token}")
    AuthSession findSessionByToken(String token);

    @Select("""
        select u.id, u.phone, u.email, u.password_hash, u.created_at
        from auth_sessions s
        join users u on u.id = s.user_id
        where s.token = #{token} and s.expires_at >= current_timestamp
        """)
    UserAccount findActiveUserByToken(String token);
}
