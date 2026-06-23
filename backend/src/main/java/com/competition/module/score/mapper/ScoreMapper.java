package com.competition.module.score.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.score.entity.Score;
import org.apache.ibatis.annotations.Mapper;

/**
 * 成绩 Mapper
 */
@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
}
