package com.mall.mall.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.common.ServiceResultEnum;
import com.mall.mall.config.annotation.TokenToMallUser;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.entity.MallUser;
import com.mall.mall.service.MallShoppingCartService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import com.mall.mall.util.Result;
import com.mall.mall.util.ResultGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MallShoppingCartAPITest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private MallShoppingCartService mallShoppingCartService;

    @InjectMocks
    private MallShoppingCartAPI mallShoppingCartAPI;

    private MallUser testUser;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        testUser = new MallUser();
        testUser.setUserId(1L);
        testUser.setNickName("testUser");
        
        mockMvc = MockMvcBuilders.standaloneSetup(mallShoppingCartAPI)
                .setCustomArgumentResolvers(new HandlerMethodArgumentResolver() {
                    @Override
                    public boolean supportsParameter(MethodParameter parameter) {
                        return parameter.hasParameterAnnotation(TokenToMallUser.class);
                    }

                    @Override
                    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
                        return testUser;
                    }
                })
                .build();
    }

    @Test
    public void testCartItemPageList() throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", 1L);
        params.put("page", 1);
        params.put("limit", 5);
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        
        List<MallShoppingCartItemVO> cartItems = new ArrayList<>();
        MallShoppingCartItemVO item = new MallShoppingCartItemVO();
        item.setCartItemId(1L);
        item.setGoodsId(100L);
        item.setGoodsCount(2);
        item.setGoodsName("Test Goods");
        cartItems.add(item);
        
        PageResult pageResult = new PageResult(cartItems, 1, 5, 1);
        
        when(mallShoppingCartService.getMyShoppingCartItems(any(PageQueryUtil.class))).thenReturn(pageResult);
        
        mockMvc.perform(get("/api/v1/shop-cart/page")
                .param("pageNumber", "1")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data.list").isArray())
                .andExpect(jsonPath("$.data.list[0].goodsId").value(100));
        
        verify(mallShoppingCartService, times(1)).getMyShoppingCartItems(any(PageQueryUtil.class));
    }

    @Test
    public void testCartItemList() throws Exception {
        List<MallShoppingCartItemVO> cartItems = new ArrayList<>();
        MallShoppingCartItemVO item = new MallShoppingCartItemVO();
        item.setCartItemId(1L);
        item.setGoodsId(100L);
        item.setGoodsCount(2);
        cartItems.add(item);
        
        when(mallShoppingCartService.getMyShoppingCartItems(1L)).thenReturn(cartItems);
        
        mockMvc.perform(get("/api/v1/shop-cart")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data").isArray());
        
        verify(mallShoppingCartService, times(1)).getMyShoppingCartItems(1L);
    }

    @Test
    public void testSaveMallShoppingCartItem_Success() throws Exception {
        SaveCartItemParam param = new SaveCartItemParam();
        param.setGoodsId(100L);
        param.setGoodsCount(2);
        
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), eq(1L)))
                .thenReturn(ServiceResultEnum.SUCCESS.getResult());
        
        mockMvc.perform(post("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
        
        verify(mallShoppingCartService, times(1)).saveMallCartItem(any(SaveCartItemParam.class), eq(1L));
    }

    @Test
    public void testSaveMallShoppingCartItem_Fail() throws Exception {
        SaveCartItemParam param = new SaveCartItemParam();
        param.setGoodsId(100L);
        param.setGoodsCount(2);
        
        when(mallShoppingCartService.saveMallCartItem(any(SaveCartItemParam.class), eq(1L)))
                .thenReturn(ServiceResultEnum.GOODS_NOT_EXIST.getResult());
        
        mockMvc.perform(post("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
        
        verify(mallShoppingCartService, times(1)).saveMallCartItem(any(SaveCartItemParam.class), eq(1L));
    }

    @Test
    public void testUpdateMallShoppingCartItem_Success() throws Exception {
        UpdateCartItemParam param = new UpdateCartItemParam();
        param.setCartItemId(1L);
        param.setGoodsCount(3);
        
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), eq(1L)))
                .thenReturn(ServiceResultEnum.SUCCESS.getResult());
        
        mockMvc.perform(put("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
        
        verify(mallShoppingCartService, times(1)).updateMallCartItem(any(UpdateCartItemParam.class), eq(1L));
    }

    @Test
    public void testUpdateMallShoppingCartItem_Fail() throws Exception {
        UpdateCartItemParam param = new UpdateCartItemParam();
        param.setCartItemId(1L);
        param.setGoodsCount(3);
        
        when(mallShoppingCartService.updateMallCartItem(any(UpdateCartItemParam.class), eq(1L)))
                .thenReturn(ServiceResultEnum.DATA_NOT_EXIST.getResult());
        
        mockMvc.perform(put("/api/v1/shop-cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param))
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
        
        verify(mallShoppingCartService, times(1)).updateMallCartItem(any(UpdateCartItemParam.class), eq(1L));
    }

    @Test
    public void testDeleteMallShoppingCartItem_Success() throws Exception {
        MallShoppingCartItem cartItem = new MallShoppingCartItem();
        cartItem.setCartItemId(1L);
        cartItem.setUserId(1L);
        
        when(mallShoppingCartService.getMallCartItemById(1L)).thenReturn(cartItem);
        when(mallShoppingCartService.deleteById(1L)).thenReturn(true);
        
        mockMvc.perform(delete("/api/v1/shop-cart/1")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200));
        
        verify(mallShoppingCartService, times(1)).getMallCartItemById(1L);
        verify(mallShoppingCartService, times(1)).deleteById(1L);
    }

    @Test
    public void testDeleteMallShoppingCartItem_Fail() throws Exception {
        MallShoppingCartItem cartItem = new MallShoppingCartItem();
        cartItem.setCartItemId(1L);
        cartItem.setUserId(1L);
        
        when(mallShoppingCartService.getMallCartItemById(1L)).thenReturn(cartItem);
        when(mallShoppingCartService.deleteById(1L)).thenReturn(false);
        
        mockMvc.perform(delete("/api/v1/shop-cart/1")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
        
        verify(mallShoppingCartService, times(1)).getMallCartItemById(1L);
        verify(mallShoppingCartService, times(1)).deleteById(1L);
    }

    @Test
    public void testDeleteMallShoppingCartItem_Forbidden() throws Exception {
        MallShoppingCartItem cartItem = new MallShoppingCartItem();
        cartItem.setCartItemId(1L);
        cartItem.setUserId(2L);
        
        when(mallShoppingCartService.getMallCartItemById(1L)).thenReturn(cartItem);
        
        mockMvc.perform(delete("/api/v1/shop-cart/1")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(500));
        
        verify(mallShoppingCartService, times(1)).getMallCartItemById(1L);
        verify(mallShoppingCartService, never()).deleteById(1L);
    }

    @Test
    public void testToSettle_Success() throws Exception {
        List<MallShoppingCartItemVO> cartItems = new ArrayList<>();
        MallShoppingCartItemVO item = new MallShoppingCartItemVO();
        item.setCartItemId(1L);
        item.setGoodsId(100L);
        item.setGoodsCount(2);
        item.setSellingPrice(100);
        cartItems.add(item);
        
        when(mallShoppingCartService.getCartItemsForSettle(anyList(), eq(1L))).thenReturn(cartItems);
        
        mockMvc.perform(get("/api/v1/shop-cart/settle")
                .param("cartItemIds", "1", "2")
                .requestAttr("tokenToMallUser", testUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value(200))
                .andExpect(jsonPath("$.data").isArray());
        
        verify(mallShoppingCartService, times(1)).getCartItemsForSettle(anyList(), eq(1L));
    }
}
