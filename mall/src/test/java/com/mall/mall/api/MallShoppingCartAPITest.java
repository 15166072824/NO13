package com.mall.mall.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.common.ServiceResultEnum;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.entity.MallUser;
import com.mall.mall.service.MallShoppingCartService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MallShoppingCartAPI.class)
public class MallShoppingCartAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallShoppingCartService mallShoppingCartService;

    @Autowired
    private ObjectMapper objectMapper;

    private MallUser testUser;
    private SaveCartItemParam testSaveParam;
    private UpdateCartItemParam testUpdateParam;
    private MallShoppingCartItem testCartItem;
    private List<MallShoppingCartItem> testCartItems;
    private PageResult testPageResult;

    @BeforeEach
    void setUp() {
        testUser = new MallUser();
        testUser.setUserId(1L);

        testSaveParam = new SaveCartItemParam();
        testSaveParam.setGoodsId(1L);
        testSaveParam.setGoodsCount(1);

        testUpdateParam = new UpdateCartItemParam();
        testUpdateParam.setCartItemId(1L);
        testUpdateParam.setGoodsCount(2);

        testCartItem = new MallShoppingCartItem();
        testCartItem.setCartItemId(1L);
        testCartItem.setUserId(1L);
        testCartItem.setGoodsId(1L);
        testCartItem.setGoodsCount(1);

        testCartItems = new ArrayList<>();
        testCartItems.add(testCartItem);

        testPageResult = new PageResult();
        testPageResult.setList(testCartItems);
        testPageResult.setTotalCount(1);
        testPageResult.setTotalPage(1);
        testPageResult.setCurrPage(1);
    }

    @Test
    @DisplayName("测试购物车列表查询 - 不分页")
    void testGetCartItems() throws Exception {
        when(mallShoppingCartService.getMyShoppingCartItems(testUser.getUserId())).thenReturn(testCartItems);
        mockMvc.perform(get("/api/v1/shop-cart")
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @Test
    @DisplayName("测试购物车列表查询 - 分页")
    void testGetCartItemsPage() throws Exception {
        when(mallShoppingCartService.getMyShoppingCartItemsPage(any(PageQueryUtil.class), eq(testUser.getUserId()))).thenReturn(testPageResult);
        mockMvc.perform(get("/api/v1/shop-cart/page")
                        .param("page", "1")
                        .param("limit", "10")
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.list.length()").value(1));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 成功")
    void testSaveMallShoppingCartItem_Success() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), eq(testUser.getUserId()))).thenReturn(ServiceResultEnum.SUCCESS.getResult());
        mockMvc.perform(post("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testSaveParam))
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 失败（商品已存在）")
    void testSaveMallShoppingCartItem_Fail_Exist() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), eq(testUser.getUserId()))).thenReturn(ServiceResultEnum.CART_ITEM_EXIST_ERROR.getResult());
        mockMvc.perform(post("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testSaveParam))
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 成功")
    void testUpdateMallShoppingCartItem_Success() throws Exception {
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), eq(testUser.getUserId()))).thenReturn(ServiceResultEnum.SUCCESS.getResult());
        mockMvc.perform(put("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUpdateParam))
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 失败（购物项不存在）")
    void testUpdateMallShoppingCartItem_Fail_NotExist() throws Exception {
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), eq(testUser.getUserId()))).thenReturn(ServiceResultEnum.CART_ITEM_NOT_EXIST_ERROR.getResult());
        mockMvc.perform(put("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUpdateParam))
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 成功")
    void testDeleteMallShoppingCartItem_Success() throws Exception {
        when(mallShoppingCartService.deleteMallCartItem(eq(1L), eq(testUser.getUserId()))).thenReturn(true);
        mockMvc.perform(delete("/api/v1/shop-cart/{cartItemId}", "1")
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 失败（无权限）")
    void testDeleteMallShoppingCartItem_Fail_NoPermission() throws Exception {
        when(mallShoppingCartService.deleteMallCartItem(eq(1L), eq(testUser.getUserId()))).thenReturn(false);
        mockMvc.perform(delete("/api/v1/shop-cart/{cartItemId}", "1")
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }

    @Test
    @DisplayName("测试结算购物项查询")
    void testGetCartItemsForSettle() throws Exception {
        when(mallShoppingCartService.getCartItemsForSettle(eq(testUser.getUserId()))).thenReturn(testCartItems);
        mockMvc.perform(get("/api/v1/shop-cart/settle")
                        .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.length()").value(1));
    }
}