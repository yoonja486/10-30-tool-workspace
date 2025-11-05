package com.kh.start.token.model.dao;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.kh.start.token.model.vo.RefrechToken;

@Mapper
public interface TokenMapper {

	@Insert("INSERT INTO BOOT_TOKEN VALUES(#{token}, #{username}, #{expiration})")
	int saveToken(RefrechToken token);
	
	@Delete("DELETE FROM BOOT_TOKEN WHERE MEMBER_ID = #{memberId}")
	void deleteToken(String memverId);
	
	@Select("SELECT TOKEN, MEMBER_ID username, EXPIRATION FROM BOOT_TOKEN WHERE TOKEN = #{refreshToken}")
	RefrechToken findByToken(String refreshToken);
}
