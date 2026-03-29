package com.mall.mall.api;

import com.mall.mall.common.Constants;
import com.mall.mall.entity.MallGoods;
import com.mall.mall.service.MallGoodsService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class MallGoodsAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallGoodsService mallGoodsService;

    private MallGoods testGoods;

    @BeforeEach
    public void setUp() {
        testGoods = new MallGoods();
        testGoods.setGoodsId(1L);
        testGoods.setGoodsName("测试商品");
        testGoods.setGoodsIntro("这是一个测试商品");
        testGoods.setGoodsCoverImg("http://test.com/img.jpg");
        testGoods.setGoodsCarousel("http://test.com/img1.jpg,http://test.com/img2.jpg");
        testGoods.setSellingPrice(100);
        testGoods.setGoodsSellStatus(Constants.SELL_STATUS_UP);
    }

    @Test
    public void testSearchWithKeyword() throws Exception {
        List<MallGoods> goodsList = Collections.singletonList(testGoods);
        PageResult pageResult = new PageResult(goodsList, 1, Constants.GOODS_SEARCH_PAGE_LIMIT, 1);

        when(mallGoodsService.searchMallGoods(any(PageQueryUtil.class))).thenReturn(pageResult);

        mockMvc.perform(get("/api/v1/search")
                        .param("keyword", "测试")
                        .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.list[0].goodsName").value("测试商品"));
    }

    @Test
    public void testSearchWithCategoryId() throws Exception {
        List<MallGoods> goodsList = Collections.singletonList(testGoods);
        PageResult pageResult = new PageResult(goodsList, 1, Constants.GOODS_SEARCH_PAGE_LIMIT, 1);

        when(mallGoodsService.searchMallGoods(any(PageQueryUtil.class))).thenReturn(pageResult);

        mockMvc.perform(get("/api/v1/search")
                        .param("goodsCategoryId", "1")
                        .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    public void testSearchWithoutParams() throws Exception {
        mockMvc.perform(get("/api/v1/search")
                        .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }

    @Test
    public void testGoodsDetail() throws Exception {
        when(mallGoodsService.getMallGoodsById(1L)).thenReturn(testGoods);

        mockMvc.perform(get("/api/v1/goods/detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.goodsName").value("测试商品"))
                .andExpect(jsonPath("$.data.goodsCarouselList[0]").value("http://test.com/img1.jpg"));
    }

    @Test
    public void testGoodsDetailWithInvalidId() throws Exception {
        mockMvc.perform(get("/api/v1/goods/detail/0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }

    @Test
    public void testGoodsDetailWithNonExistentId() throws Exception {
        when(mallGoodsService.getMallGoodsById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/v1/goods/detail/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }
}
