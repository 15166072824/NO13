package com.mall.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.mall.api.MallShoppingCartAPI;
import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.config.annotation.TokenToMallUser;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.entity.MallUser;
import com.mall.mall.service.MallShoppingCartService;
import com.mall.mall.util.Result;
import com.mall.mall.util.ResultGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MallShoppingCartAPI.class)
public class MallShoppingCartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallShoppingCartService mallShoppingCartService;

    @Autowired
    private ObjectMapper objectMapper;

    private MallUser mockUser;
    private MallShoppingCartItem mockCartItem;
    private MallShoppingCartItemVO mockCartItemVO;

    @BeforeEach
    void setUp() {
        // 初始化模拟用户
        mockUser = new MallUser();
        mockUser.setUserId(1L);
        mockUser.setLoginName("testUser");

        // 初始化模拟购物项
        mockCartItem = new MallShoppingCartItem();
        mockCartItem.setCartItemId(1L);
        mockCartItem.setUserId(1L);
        mockCartItem.setGoodsId(1L);
        mockCartItem.setGoodsCount(2);

        // 初始化模拟购物项VO
        mockCartItemVO = new MallShoppingCartItemVO();
        mockCartItemVO.setCartItemId(1L);
        mockCartItemVO.setGoodsId(1L);
        mockCartItemVO.setGoodsCount(2);
        mockCartItemVO.setGoodsName("测试商品");
        mockCartItemVO.setSellingPrice(100);
    }

    @Test
    void testCartItemPageList() throws Exception {
        // 准备测试数据
        List<MallShoppingCartItemVO> cartItemVOList = Collections.singletonList(mockCartItemVO);

        // 模拟服务层返回结果
        given(mallShoppingCartService.getMyShoppingCartItems(anyMap())).willReturn(null);

        // 执行测试
        mockMvc.perform(get("/api/v1/shop-cart/page")
                        .param("pageNumber", "1")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    void testCartItemList() throws Exception {
        // 准备测试数据
        List<MallShoppingCartItemVO> cartItemVOList = Collections.singletonList(mockCartItemVO);

        // 模拟服务层返回结果
        given(mallShoppingCartService.getMyShoppingCartItems(1L)).willReturn(cartItemVOList);

        // 执行测试
        mockMvc.perform(get("/api/v1/shop-cart")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data[0].cartItemId").value(1));
    }

    @Test
    void testSaveMallShoppingCartItem_Success() throws Exception {
        // 准备测试数据
        SaveCartItemParam saveCartItemParam = new SaveCartItemParam();
        saveCartItemParam.setGoodsId(1L);
        saveCartItemParam.setGoodsCount(2);

        // 模拟服务层返回成功
        given(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), anyLong()))
                .willReturn("success");

        // 执行测试
        mockMvc.perform(post("/api/v1/shop-cart")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saveCartItemParam)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    void testUpdateMallShoppingCartItem_Success() throws Exception {
        // 准备测试数据
        UpdateCartItemParam updateCartItemParam = new UpdateCartItemParam();
        updateCartItemParam.setCartItemId(1L);
        updateCartItemParam.setGoodsCount(3);

        // 模拟服务层返回成功
        given(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), anyLong()))
                .willReturn("success");

        // 执行测试
        mockMvc.perform(put("/api/v1/shop-cart")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateCartItemParam)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    void testDeleteMallShoppingCartItem_Success() throws Exception {
        // 模拟服务层返回结果
        given(mallShoppingCartService.getMallCartItemById(1L)).willReturn(mockCartItem);
        given(mallShoppingCartService.deleteById(1L)).willReturn(true);

        // 执行测试
        mockMvc.perform(delete("/api/v1/shop-cart/1")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }

    @Test
    void testDeleteMallShoppingCartItem_Forbidden() throws Exception {
        // 创建其他用户的购物项
        MallShoppingCartItem otherCartItem = new MallShoppingCartItem();
        otherCartItem.setCartItemId(2L);
        otherCartItem.setUserId(2L);

        // 模拟服务层返回结果
        given(mallShoppingCartService.getMallCartItemById(2L)).willReturn(otherCartItem);

        // 执行测试
        mockMvc.perform(delete("/api/v1/shop-cart/2")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
    }

    @Test
    void testToSettle() throws Exception {
        // 准备测试数据
        List<MallShoppingCartItemVO> cartItemVOList = Collections.singletonList(mockCartItemVO);

        // 模拟服务层返回结果
        given(mallShoppingCartService.getCartItemsForSettle(anyList(), anyLong()))
                .willReturn(cartItemVOList);

        // 执行测试
        mockMvc.perform(get("/api/v1/shop-cart/settle")
                        .param("cartItemIds", "1")
                        .requestAttr("user", mockUser)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
    }
}
