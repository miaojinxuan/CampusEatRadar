package com.fugs.eat.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.Test;

import java.io.InputStream;

import static org.junit.Assert.assertNotNull;

/**
 * 亮点功能 Mapper XML 冒烟测试：不连库，只校验 XML 结构与语句注册。
 * 避免动态 SQL 标签写错直到部署启动才暴露。
 */
public class HighlightMapperXmlSmokeTest {

    @Test
    public void mapperXmlParsesAndRegistersStatements() throws Exception {
        Configuration configuration = new Configuration();
        configuration.addMapper(HighlightMapper.class);
        try (InputStream in = Resources.getResourceAsStream("mapper/HighlightMapper.xml")) {
            new XMLMapperBuilder(in, configuration,
                    "mapper/HighlightMapper.xml", configuration.getSqlFragments()).parse();
        }
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectThreeCardCandidates"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectWrappedSummary"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectWrappedTopDishes"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectWrappedTopCanteens"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectPublicTasteProfiles"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectUserDishNames"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectWishRows"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectWishTags"));
        assertNotNull(configuration.getMappedStatement(
                "com.fugs.eat.mapper.HighlightMapper.selectReviewTrustRows"));
    }
}
