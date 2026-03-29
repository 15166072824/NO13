package com.mall.mall.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.common.Constants;
import com.mall.mall.common.ServiceResultEnum;
import com.mall.mall.config.annotation.TokenToMallUser;
import com.mall.mall.config.handler.TokenToMallUserMethodArgumentResolver;
import com.mall.mall.entity.MallUser;
import com.mall.mall.service.MallShoppingCartService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import com.mall.mall.util.ResultGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MallShoppingCartAPI.class)
@Import({TokenToMallUserMethodArgumentResolver.class, ResultGenerator.class})
@DisplayName("购物车API层测试")
public class MallShoppingCartAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MallShoppingCartService mallShoppingCartService;

    private MallUser testUser;
    private SaveCartItemParam testSaveParam;
    private UpdateCartItemParam testUpdateParam;
    private MallShoppingCartItemVO testCartItemVO;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testUser = new MallUser();
        testUser.setUserId(1L);
        testUser.setLoginName("testuser");
        testUser.setNickName("测试用户");

        testSaveParam = new SaveCartItemParam();
        testSaveParam.setGoodsId(100L);
        testSaveParam.setGoodsCount(2);

        testUpdateParam = new UpdateCartItemParam();
        testUpdateParam.setCartItemId(1L);
        testUpdateParam.setGoodsCount(3);

        testCartItemVO = new MallShoppingCartItemVO();
        testCartItemVO.setCartItemId(1L);
        testCartItemVO.setGoodsId(100L);
        testCartItemVO.setGoodsCount(2);
        testCartItemVO.setGoodsName("测试商品");
        testCartItemVO.setGoodsCoverImg("test.jpg");
        testCartItemVO.setSellingPrice(100);
    }

    @Test
    @DisplayName("测试获取购物车列表(分页)")
    void testCartItemPageList() throws Exception {
        // 模拟分页结果
        List<MallShoppingCartItemVO> cartItems = Collections.singletonList(testCartItemVO);
        PageResult pageResult = new PageResult(cartItems, 1, Constants.SHOPPING_CART_PAGE_LIMIT, 1);

        when(mallShoppingCartService.getMyShoppingCartItems(any(PageQueryUtil.class))).thenReturn(pageResult);

        mockMvc.perform(get("/api/v1/shop-cart/page")
                .param("pageNumber", "1")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(200)))
                .andExpect(jsonPath("$.data.totalCount", is(1)))
                .andExpect(jsonPath("$.data.list", hasSize(1)));
    }

    @Test
    @DisplayName("测试获取购物车列表(不分页)")
    void testCartItemList() throws Exception {
        List<MallShoppingCartItemVO> cartItems = Collections.singletonList(testCartItemVO);

        when(mallShoppingCartService.getMyShoppingCartItems(testUser.getUserId())).thenReturn(cartItems);

        mockMvc.perform(get("/api/v1/shop-cart")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(200)))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 成功")
    void testSaveMallShoppingCartItem_Success() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), eq(testUser.getUserId())))
                .thenReturn(ServiceResultEnum.SUCCESS.getResult());

        mockMvc.perform(post("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testSaveParam))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(200)));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 失败")
    void testSaveMallShoppingCartItem_Fail() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), eq(testUser.getUserId())))
                .thenReturn(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult());

        mockMvc.perform(post("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testSaveParam))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(500)));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 成功")
    void testUpdateMallShoppingCartItem_Success() throws Exception {
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), eq(testUser.getUserId())))
                .thenReturn(ServiceResultEnum.SUCCESS.getResult());

        mockMvc.perform(put("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testUpdateParam))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(200)));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 失败")
    void testUpdateMallShoppingCartItem_Fail() throws Exception {
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), eq(testUser.getUserId())))
                .thenReturn(ServiceResultEnum.DATA_NOT_EXIST.getResult());

        mockMvc.perform(put("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testUpdateParam))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(500)));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 成功")
    void testDeleteMallShoppingCartItem_Success() throws Exception {
        Long cartItemId = 1L;
        com.mall.mall.entity.MallShoppingCartItem cartItem = new com.mall.mall.entity.MallShoppingCartItem();
        cartItem.setCartItemId(cartItemId);
        cartItem.setUserId(testUser.getUserId());

        when(mallShoppingCartService.getMallCartItemById(cartItemId)).thenReturn(cartItem);
        when(mallShoppingCartService.deleteById(cartItemId)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/shop-cart/{MallShoppingCartItemId}", cartItemId)
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(200)));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 无权限")
    void testDeleteMallShoppingCartItem_Forbidden() throws Exception {
        Long cartItemId = 1L;
        com.mall.mall.entity.MallShoppingCartItem cartItem = new com.mall.mall.entity.MallShoppingCartItem();
        cartItem.setCartItemId(cartItemId);
        cartItem.setUserId(2L); // 不同的用户ID

        when(mallShoppingCartService.getMallCartItemById(cartItemId)).thenReturn(cartItem);

        mockMvc.perform(delete("/api/v1/shop-cart/{MallShoppingCartItemId}", cartItemId)
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(500)))
                .andExpect(jsonPath("$.message", is(ServiceResultEnum.REQUEST_FORBIDEN_ERROR.getResult())));
    }

    @Test
    @DisplayName("测试获取结算购物项")
    void testToSettle() throws Exception {
        Long[] cartItemIds = {1L};
        List<MallShoppingCartItemVO> cartItems = Collections.singletonList(testCartItemVO);

        when(mallShoppingCartService.getCartItemsForSettle(anyList(), eq(testUser.getUserId()))).thenReturn(cartItems);

        mockMvc.perform(get("/api/v1/shop-cart/settle")
                .param("cartItemIds", cartItemIds)
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode", is(200)))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
}
