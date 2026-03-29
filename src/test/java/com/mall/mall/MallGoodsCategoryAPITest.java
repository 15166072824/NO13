package com.mall.mall;

import com.mall.mall.api.vo.MallIndexCategoryVO;
import com.mall.mall.service.MallCategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 商品分类模块API测试类
 * 遵循Spring Boot 2.X官方测试编码规范
 */
@SpringBootTest
@AutoConfigureMockMvc
public class MallGoodsCategoryAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallCategoryService mallCategoryService;

    /**
     * 测试商品分类列表接口 - 正常场景
     */
    @Test
    public void testGetCategories() throws Exception {
        // 准备测试数据
        MallIndexCategoryVO category1 = new MallIndexCategoryVO();
        category1.setCategoryId(1L);
        category1.setCategoryLevel(1);
        category1.setCategoryName("一级分类1");

        MallIndexCategoryVO category2 = new MallIndexCategoryVO();
        category2.setCategoryId(2L);
        category2.setCategoryLevel(1);
        category2.setCategoryName("一级分类2");

        List<MallIndexCategoryVO> categoryList = Arrays.asList(category1, category2);

        // 模拟service层行为
        when(mallCategoryService.getCategoriesForIndex()).thenReturn(categoryList);

        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].categoryName").value("一级分类1"))
                .andExpect(jsonPath("$.data[1].categoryName").value("一级分类2"));
    }

    /**
     * 测试商品分类列表接口 - 异常场景（无分类数据）
     */
    @Test
    public void testGetCategoriesEmpty() throws Exception {
        // 模拟service层行为 - 无分类数据
        when(mallCategoryService.getCategoriesForIndex()).thenReturn(Collections.emptyList());

        // 执行测试并验证结果 - 应该返回异常
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("数据不存在"));
    }
}