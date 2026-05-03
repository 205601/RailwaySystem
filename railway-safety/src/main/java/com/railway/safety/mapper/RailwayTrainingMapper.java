package com.railway.safety.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RailwayTrainingMapper {
    @Select("select count(1) from railway_training_plan where plan_id = #{planId}")
    Long countPlan(@Param("planId") Long planId);

    @Select("select count(1) from railway_user where user_id = #{userId} and status = 1")
    Long countActiveUser(@Param("userId") Long userId);

    @Select("select p.plan_id as planId, p.topic, p.training_time as trainingTime, p.location, p.lecturer, p.content, p.status, "
            + "ifnull(s.signinCount, 0) as signinCount, ifnull(sc.scoreCount, 0) as scoreCount, ifnull(sc.avgScore, 0) as avgScore "
            + "from railway_training_plan p "
            + "left join (select plan_id, count(1) as signinCount from railway_training_signin group by plan_id) s on s.plan_id = p.plan_id "
            + "left join (select plan_id, count(1) as scoreCount, round(avg(score), 2) as avgScore from railway_training_score group by plan_id) sc on sc.plan_id = p.plan_id "
            + "order by p.training_time desc")
    List<Map<String, Object>> planList();

    @Select("select si.signin_id as signinId, si.plan_id as planId, si.user_id as userId, u.username, u.nickname, si.signin_time as signinTime "
            + "from railway_training_signin si left join railway_user u on u.user_id = si.user_id "
            + "where (#{planId} is null or si.plan_id = #{planId}) order by si.signin_time desc")
    List<Map<String, Object>> signinList(@Param("planId") Long planId);

    @Select("select sc.score_id as scoreId, sc.plan_id as planId, sc.user_id as userId, u.username, u.nickname, sc.score, sc.qualified "
            + "from railway_training_score sc left join railway_user u on u.user_id = sc.user_id "
            + "where (#{planId} is null or sc.plan_id = #{planId}) order by sc.score_id desc")
    List<Map<String, Object>> scoreList(@Param("planId") Long planId);

    @Insert("insert into railway_training_plan(topic, training_time, location, lecturer, content, status, create_by) "
            + "values(#{topic}, #{trainingTime}, #{location}, #{lecturer}, #{content}, #{status}, #{createBy})")
    int insertPlan(@Param("topic") String topic, @Param("trainingTime") String trainingTime, @Param("location") String location,
                   @Param("lecturer") String lecturer, @Param("content") String content, @Param("status") Integer status, @Param("createBy") String createBy);

    @Insert("insert into railway_training_signin(plan_id, user_id, signin_time, create_by) values(#{planId}, #{userId}, now(), #{createBy})")
    int insertSignin(@Param("planId") Long planId, @Param("userId") Long userId, @Param("createBy") String createBy);

    @Insert("insert into railway_training_score(plan_id, user_id, score, qualified, create_by) values(#{planId}, #{userId}, #{score}, #{qualified}, #{createBy}) "
            + "on duplicate key update score = values(score), qualified = values(qualified), update_time = now(), update_by = values(create_by)")
    int upsertScore(@Param("planId") Long planId, @Param("userId") Long userId, @Param("score") Double score,
                    @Param("qualified") Integer qualified, @Param("createBy") String createBy);
}
