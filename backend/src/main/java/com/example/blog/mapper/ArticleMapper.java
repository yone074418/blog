package com.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.blog.entity.Article;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ArticleMapper extends BaseMapper<Article> {

    @Update("""
            UPDATE blog_article
            SET is_deleted = 1,
                delete_time = #{deleteTime},
                update_time = #{deleteTime}
            WHERE id = #{id}
              AND is_deleted = 0
            """)
    int softDeleteById(@Param("id") Long id, @Param("deleteTime") LocalDateTime deleteTime);
}
