package com.mall.mall.api;

import com.mall.mall.api.vo.MallIndexCategoryVO;
import com.mall.mall.api.vo.SecondLevelCategoryVO;
import com.mall.mall.api.vo.ThirdLevelCategoryVO;
import com.mall.mall.service.MallCategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class MallGoodsCategoryAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallCategoryService mallCategoryService;

    private List<MallIndexCategoryVO> testCategories;

    @BeforeEach
    public void setUp() {
        testCategories = new ArrayList<>();
        
        MallIndexCategoryVO firstLevelCategory = new MallIndexCategoryVO();
        firstLevelCategory.setCategoryId(1L);
        firstLevelCategory.setCategoryName("电子产品");
        
        SecondLevelCategoryVO secondLevelCategory = new SecondLevelCategoryVO();
        secondLevelCategory.setCategoryId(11L);
        secondLevelCategory.setCategoryName("手机");
        
        ThirdLevelCategoryVO thirdLevelCategory = new ThirdLevelCategoryVO();
        thirdLevelCategory.setCategoryId(111L);
        thirdLevelCategory.setCategoryName("智能手机");
        
        secondLevelCategory.setThirdLevelCategoryVOS(Collections.singletonList(thirdLevelCategory));
        firstLevelCategory.setSecondLevelCategoryVOS(Collections.singletonList(secondLevelCategory));
        
        testCategories.add(firstLevelCategory);
    }

    @Test
    public void testGetCategories() throws Exception {
        when(mallCategoryService.getCategoriesForIndex()).thenReturn(testCategories);

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data[0].categoryName").value("电子产品"))
                .andExpect(jsonPath("$.data[0].secondLevelCategoryVOS[0].categoryName").value("手机"))
                .andExpect(jsonPath("$.data[0].secondLevelCategoryVOS[0].thirdLevelCategoryVOS[0].categoryName").value("智能手机"));
    }

    @Test
    public void testGetCategoriesEmpty() throws Exception {
        when(mallCategoryService.getCategoriesForIndex()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }
}
