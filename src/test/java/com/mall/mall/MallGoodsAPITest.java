package com.mall.mall;

import com.mall.mall.api.vo.MallGoodsDetailVO;
import com.mall.mall.api.vo.MallSearchGoodsVO;
import com.mall.mall.config.handler.TokenToMallUserMethodArgumentResolver;
import com.mall.mall.entity.MallGoods;
import com.mall.mall.entity.MallUser;
import com.mall.mall.service.MallGoodsService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 商品模块API测试类
 * 遵循Spring Boot 2.X官方测试编码规范
 */
@SpringBootTest
@AutoConfigureMockMvc
public class MallGoodsAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallGoodsService mallGoodsService;

    @MockBean
    private TokenToMallUserMethodArgumentResolver tokenToMallUserMethodArgumentResolver;

    @Configuration
    static class TestConfig implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new TokenToMallUserMethodArgumentResolver() {
                @Override
                public boolean supportsParameter(org.springframework.core.MethodParameter parameter) {
                    return parameter.getParameterType().equals(MallUser.class);
                }

                @Override
                public Object resolveArgument(org.springframework.core.MethodParameter parameter, org.springframework.web.method.support.ModelAndViewContainer mavContainer, org.springframework.web.context.request.NativeWebRequest webRequest, org.springframework.web.bind.support.WebDataBinderFactory binderFactory) throws Exception {
                    MallUser user = new MallUser();
                    user.setUserId(1L);
                    user.setNickName("testUser");
                    return user;
                }
            });
        }
    }

    /**
     * 测试商品搜索接口 - 正常场景
     */
    @Test
    public void testSearchGoodsWithKeyword() throws Exception {
        // 准备测试数据
        MallSearchGoodsVO goods1 = new MallSearchGoodsVO();
        goods1.setGoodsId(1L);
        goods1.setGoodsName("测试商品1");
        goods1.setGoodsIntro("这是测试商品1的简介");
        goods1.setGoodsCoverImg("test1.jpg");
        goods1.setSellingPrice(100);

        MallSearchGoodsVO goods2 = new MallSearchGoodsVO();
        goods2.setGoodsId(2L);
        goods2.setGoodsName("测试商品2");
        goods2.setGoodsIntro("这是测试商品2的简介");
        goods2.setGoodsCoverImg("test2.jpg");
        goods2.setSellingPrice(200);

        List<MallSearchGoodsVO> goodsList = Arrays.asList(goods1, goods2);
        PageResult pageResult = new PageResult(goodsList, 2, 10, 1);

        // 模拟service层行为
        when(mallGoodsService.searchMallGoods(any(PageQueryUtil.class))).thenReturn(pageResult);

        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/search")
                .param("keyword", "测试")
                .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.list").isArray())
                .andExpect(jsonPath("$.data.list.length()").value(2))
                .andExpect(jsonPath("$.data.list[0].goodsName").value("测试商品1"))
                .andExpect(jsonPath("$.data.list[1].goodsName").value("测试商品2"));
    }

    /**
     * 测试商品搜索接口 - 分类搜索
     */
    @Test
    public void testSearchGoodsWithCategory() throws Exception {
        // 准备测试数据
        MallSearchGoodsVO goods = new MallSearchGoodsVO();
        goods.setGoodsId(3L);
        goods.setGoodsName("分类商品");
        goods.setGoodsIntro("分类商品简介");
        goods.setGoodsCoverImg("category.jpg");
        goods.setSellingPrice(150);

        List<MallSearchGoodsVO> goodsList = Arrays.asList(goods);
        PageResult pageResult = new PageResult(goodsList, 1, 10, 1);

        // 模拟service层行为
        when(mallGoodsService.searchMallGoods(any(PageQueryUtil.class))).thenReturn(pageResult);

        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/search")
                .param("goodsCategoryId", "10")
                .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.list.length()").value(1))
                .andExpect(jsonPath("$.data.list[0].goodsName").value("分类商品"));
    }

    /**
     * 测试商品搜索接口 - 异常场景（无搜索参数）
     */
    @Test
    public void testSearchGoodsWithoutParams() throws Exception {
        // 执行测试并验证结果 - 应该返回异常
        mockMvc.perform(get("/api/v1/search")
                .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("非法的搜索参数"));
    }

    /**
     * 测试商品详情查询接口 - 正常场景
     */
    @Test
    public void testGetGoodsDetail() throws Exception {
        // 准备测试数据
        MallGoods goods = new MallGoods();
        goods.setGoodsId(1L);
        goods.setGoodsName("详细商品");
        goods.setGoodsIntro("详细商品简介");
        goods.setGoodsCoverImg("detail.jpg");
        goods.setGoodsDetailContent("商品详情内容");
        goods.setOriginalPrice(200);
        goods.setSellingPrice(150);
        goods.setStockNum(100);
        goods.setGoodsSellStatus(0); // 0表示上架
        goods.setGoodsCarousel("img1.jpg,img2.jpg,img3.jpg");

        // 模拟service层行为
        when(mallGoodsService.getMallGoodsById(1L)).thenReturn(goods);

        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/goods/detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.goodsName").value("详细商品"))
                .andExpect(jsonPath("$.data.goodsIntro").value("详细商品简介"))
                .andExpect(jsonPath("$.data.sellingPrice").value(150))
                .andExpect(jsonPath("$.data.goodsCarouselList").isArray())
                .andExpect(jsonPath("$.data.goodsCarouselList.length()").value(3));
    }

    /**
     * 测试商品详情查询接口 - 异常场景（无效商品ID）
     */
    @Test
    public void testGetGoodsDetailWithInvalidId() throws Exception {
        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/goods/detail/0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("参数异常"));
    }

    /**
     * 测试商品详情查询接口 - 异常场景（商品不存在）
     */
    @Test
    public void testGetGoodsDetailNotExist() throws Exception {
        // 模拟service层行为 - 商品不存在
        when(mallGoodsService.getMallGoodsById(999L)).thenReturn(null);

        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/goods/detail/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("参数异常"));
    }

    /**
     * 测试商品详情查询接口 - 异常场景（商品已下架）
     */
    @Test
    public void testGetGoodsDetailPutDown() throws Exception {
        // 准备测试数据
        MallGoods goods = new MallGoods();
        goods.setGoodsId(2L);
        goods.setGoodsName("已下架商品");
        goods.setGoodsSellStatus(1); // 1表示下架

        // 模拟service层行为
        when(mallGoodsService.getMallGoodsById(2L)).thenReturn(goods);

        // 执行测试并验证结果
        mockMvc.perform(get("/api/v1/goods/detail/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("商品已下架"));
    }
}