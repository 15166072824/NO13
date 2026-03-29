package com.mall.mall;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.common.Constants;
import com.mall.mall.common.ServiceResultEnum;
import com.mall.mall.config.handler.TokenToMallUserMethodArgumentResolver;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.entity.MallUser;
import com.mall.mall.service.MallShoppingCartService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class MallShoppingCartAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MallShoppingCartService mallShoppingCartService;

    @MockBean
    private TokenToMallUserMethodArgumentResolver tokenToMallUserMethodArgumentResolver;

    @Autowired
    private ObjectMapper objectMapper;

    private MallUser testUser;
    private SaveCartItemParam saveCartItemParam;
    private UpdateCartItemParam updateCartItemParam;
    private MallShoppingCartItem mallShoppingCartItem;
    private MallShoppingCartItemVO mallShoppingCartItemVO;

    @BeforeEach
    void setUp() throws Exception {
        testUser = new MallUser();
        testUser.setUserId(1L);
        testUser.setLoginName("testUser");

        saveCartItemParam = new SaveCartItemParam();
        saveCartItemParam.setGoodsId(100L);
        saveCartItemParam.setGoodsCount(2);

        updateCartItemParam = new UpdateCartItemParam();
        updateCartItemParam.setCartItemId(1L);
        updateCartItemParam.setGoodsCount(5);

        mallShoppingCartItem = new MallShoppingCartItem();
        mallShoppingCartItem.setCartItemId(1L);
        mallShoppingCartItem.setUserId(1L);
        mallShoppingCartItem.setGoodsId(100L);
        mallShoppingCartItem.setGoodsCount(2);
        mallShoppingCartItem.setCreateTime(new Date());
        mallShoppingCartItem.setUpdateTime(new Date());

        mallShoppingCartItemVO = new MallShoppingCartItemVO();
        mallShoppingCartItemVO.setCartItemId(1L);
        mallShoppingCartItemVO.setGoodsId(100L);
        mallShoppingCartItemVO.setGoodsCount(2);
        mallShoppingCartItemVO.setGoodsName("测试商品");
        mallShoppingCartItemVO.setGoodsCoverImg("/test/img.jpg");
        mallShoppingCartItemVO.setSellingPrice(100);

        when(tokenToMallUserMethodArgumentResolver.supportsParameter(any())).thenReturn(true);
        when(tokenToMallUserMethodArgumentResolver.resolveArgument(any(), any(), any(), any())).thenReturn(testUser);
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 成功")
    void testSaveCartItem_Success() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), anyLong()))
                .thenReturn(ServiceResultEnum.SUCCESS.getResult());

        mockMvc.perform(post("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saveCartItemParam))
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.message").value("SUCCESS"));

        verify(mallShoppingCartService, times(1)).saveMallCartItem(any(SaveCartItemParam.class), eq(1L));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 商品不存在")
    void testSaveCartItem_GoodsNotExist() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), anyLong()))
                .thenReturn(ServiceResultEnum.GOODS_NOT_EXIST.getResult());

        mockMvc.perform(post("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saveCartItemParam))
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500))
                .andExpect(jsonPath("$.message").value(ServiceResultEnum.GOODS_NOT_EXIST.getResult()));

        verify(mallShoppingCartService, times(1)).saveMallCartItem(any(SaveCartItemParam.class), eq(1L));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 数量超出限制")
    void testSaveCartItem_CountLimit() throws Exception {
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), anyLong()))
                .thenReturn(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult());

        mockMvc.perform(post("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saveCartItemParam))
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500))
                .andExpect(jsonPath("$.message").value(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult()));

        verify(mallShoppingCartService, times(1)).saveMallCartItem(any(SaveCartItemParam.class), eq(1L));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 成功")
    void testUpdateCartItem_Success() throws Exception {
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), anyLong()))
                .thenReturn(ServiceResultEnum.SUCCESS.getResult());

        mockMvc.perform(put("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateCartItemParam))
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.message").value("SUCCESS"));

        verify(mallShoppingCartService, times(1)).updateMallCartItem(any(UpdateCartItemParam.class), eq(1L));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 购物项不存在")
    void testUpdateCartItem_NotExist() throws Exception {
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), anyLong()))
                .thenReturn(ServiceResultEnum.DATA_NOT_EXIST.getResult());

        mockMvc.perform(put("/api/v1/shop-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateCartItemParam))
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500))
                .andExpect(jsonPath("$.message").value(ServiceResultEnum.DATA_NOT_EXIST.getResult()));

        verify(mallShoppingCartService, times(1)).updateMallCartItem(any(UpdateCartItemParam.class), eq(1L));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 成功")
    void testDeleteCartItem_Success() throws Exception {
        when(mallShoppingCartService.getMallCartItemById(anyLong())).thenReturn(mallShoppingCartItem);
        when(mallShoppingCartService.deleteById(anyLong())).thenReturn(true);

        mockMvc.perform(delete("/api/v1/shop-cart/1")
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.message").value("SUCCESS"));

        verify(mallShoppingCartService, times(1)).getMallCartItemById(eq(1L));
        verify(mallShoppingCartService, times(1)).deleteById(eq(1L));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 无权限")
    void testDeleteCartItem_Forbidden() throws Exception {
        MallShoppingCartItem otherUserItem = new MallShoppingCartItem();
        otherUserItem.setCartItemId(1L);
        otherUserItem.setUserId(2L);
        otherUserItem.setGoodsId(100L);

        when(mallShoppingCartService.getMallCartItemById(anyLong())).thenReturn(otherUserItem);

        mockMvc.perform(delete("/api/v1/shop-cart/1")
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500))
                .andExpect(jsonPath("$.message").value(ServiceResultEnum.REQUEST_FORBIDEN_ERROR.getResult()));

        verify(mallShoppingCartService, times(1)).getMallCartItemById(eq(1L));
        verify(mallShoppingCartService, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("测试获取购物车列表 - 不分页")
    void testGetCartItemList() throws Exception {
        List<MallShoppingCartItemVO> cartList = Collections.singletonList(mallShoppingCartItemVO);
        when(mallShoppingCartService.getMyShoppingCartItems(anyLong())).thenReturn(cartList);

        mockMvc.perform(get("/api/v1/shop-cart")
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data[0].cartItemId").value(1))
                .andExpect(jsonPath("$.data[0].goodsName").value("测试商品"));

        verify(mallShoppingCartService, times(1)).getMyShoppingCartItems(eq(1L));
    }

    @Test
    @DisplayName("测试获取购物车列表 - 分页")
    void testGetCartItemPageList() throws Exception {
        List<MallShoppingCartItemVO> cartList = Collections.singletonList(mallShoppingCartItemVO);
        PageResult pageResult = new PageResult(cartList, 1, Constants.SHOPPING_CART_PAGE_LIMIT, 1);
        when(mallShoppingCartService.getMyShoppingCartItems(any(PageQueryUtil.class))).thenReturn(pageResult);

        mockMvc.perform(get("/api/v1/shop-cart/page")
                        .param("pageNumber", "1")
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.list[0].cartItemId").value(1))
                .andExpect(jsonPath("$.data.totalCount").value(1));

        verify(mallShoppingCartService, times(1)).getMyShoppingCartItems(any(PageQueryUtil.class));
    }

    @Test
    @DisplayName("测试结算购物车商品")
    void testToSettle() throws Exception {
        List<MallShoppingCartItemVO> cartList = Collections.singletonList(mallShoppingCartItemVO);
        when(mallShoppingCartService.getCartItemsForSettle(anyList(), anyLong())).thenReturn(cartList);

        mockMvc.perform(get("/api/v1/shop-cart/settle")
                        .param("cartItemIds", "1")
                        .header("token", "testtoken12345678901234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data[0].cartItemId").value(1));

        verify(mallShoppingCartService, times(1)).getCartItemsForSettle(anyList(), eq(1L));
    }
}
