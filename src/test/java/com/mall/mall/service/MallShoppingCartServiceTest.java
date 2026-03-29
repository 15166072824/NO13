package com.mall.mall.service;

import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.common.Constants;
import com.mall.mall.common.ServiceResultEnum;
import com.mall.mall.dao.MallGoodsMapper;
import com.mall.mall.dao.MallShoppingCartItemMapper;
import com.mall.mall.entity.MallGoods;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.service.impl.MallShoppingCartServiceImpl;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MallShoppingCartServiceTest {

    @Mock
    private MallShoppingCartItemMapper mallShoppingCartItemMapper;

    @Mock
    private MallGoodsMapper mallGoodsMapper;

    @InjectMocks
    private MallShoppingCartServiceImpl mallShoppingCartService;

    private MallShoppingCartItem testCartItem;
    private MallGoods testGoods;
    private SaveCartItemParam saveCartItemParam;
    private UpdateCartItemParam updateCartItemParam;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        
        testCartItem = new MallShoppingCartItem();
        testCartItem.setCartItemId(1L);
        testCartItem.setUserId(1L);
        testCartItem.setGoodsId(100L);
        testCartItem.setGoodsCount(2);
        testCartItem.setCreateTime(new Date());
        testCartItem.setUpdateTime(new Date());
        
        testGoods = new MallGoods();
        testGoods.setGoodsId(100L);
        testGoods.setGoodsName("Test Goods");
        testGoods.setGoodsCoverImg("/test/img.jpg");
        testGoods.setSellingPrice(100);
        
        saveCartItemParam = new SaveCartItemParam();
        saveCartItemParam.setGoodsId(100L);
        saveCartItemParam.setGoodsCount(2);
        
        updateCartItemParam = new UpdateCartItemParam();
        updateCartItemParam.setCartItemId(1L);
        updateCartItemParam.setGoodsCount(3);
    }

    @Test
    public void testSaveMallCartItem_Success() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(1L, 100L)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(100L)).thenReturn(testGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(1L)).thenReturn(0);
        when(mallShoppingCartItemMapper.insertSelective(any(MallShoppingCartItem.class))).thenReturn(1);
        
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.SUCCESS.getResult(), result);
        verify(mallShoppingCartItemMapper, times(1)).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testSaveMallCartItem_GoodsNotExist() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(1L, 100L)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(100L)).thenReturn(null);
        
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.GOODS_NOT_EXIST.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testSaveMallCartItem_ItemCountZero() {
        saveCartItemParam.setGoodsCount(0);
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(1L, 100L)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(100L)).thenReturn(testGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(1L)).thenReturn(0);
        
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testSaveMallCartItem_ItemCountExceedLimit() {
        saveCartItemParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(1L, 100L)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(100L)).thenReturn(testGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(1L)).thenReturn(0);
        
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testSaveMallCartItem_TotalItemExceedLimit() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(1L, 100L)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(100L)).thenReturn(testGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(1L)).thenReturn(Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER + 1);
        
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_TOTAL_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testUpdateMallCartItem_Success() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(1L)).thenReturn(testCartItem);
        when(mallShoppingCartItemMapper.updateByPrimaryKeySelective(any(MallShoppingCartItem.class))).thenReturn(1);
        
        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.SUCCESS.getResult(), result);
        verify(mallShoppingCartItemMapper, times(1)).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testUpdateMallCartItem_ItemNotExist() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(1L)).thenReturn(null);
        
        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.DATA_NOT_EXIST.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testUpdateMallCartItem_ItemCountExceedLimit() {
        updateCartItemParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);
        when(mallShoppingCartItemMapper.selectByPrimaryKey(1L)).thenReturn(testCartItem);
        
        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);
        
        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    public void testDeleteById_Success() {
        when(mallShoppingCartItemMapper.deleteByPrimaryKey(1L)).thenReturn(1);
        
        Boolean result = mallShoppingCartService.deleteById(1L);
        
        assertTrue(result);
        verify(mallShoppingCartItemMapper, times(1)).deleteByPrimaryKey(1L);
    }

    @Test
    public void testDeleteById_Fail() {
        when(mallShoppingCartItemMapper.deleteByPrimaryKey(1L)).thenReturn(0);
        
        Boolean result = mallShoppingCartService.deleteById(1L);
        
        assertFalse(result);
        verify(mallShoppingCartItemMapper, times(1)).deleteByPrimaryKey(1L);
    }

    @Test
    public void testGetMyShoppingCartItems() {
        List<MallShoppingCartItem> cartItems = Arrays.asList(testCartItem);
        when(mallShoppingCartItemMapper.selectByUserId(1L, Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER)).thenReturn(cartItems);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(Arrays.asList(testGoods));
        
        List<MallShoppingCartItemVO> result = mallShoppingCartService.getMyShoppingCartItems(1L);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getGoodsId());
        verify(mallShoppingCartItemMapper, times(1)).selectByUserId(1L, Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER);
    }

    @Test
    public void testGetCartItemsForSettle() {
        List<Long> cartItemIds = Arrays.asList(1L);
        List<MallShoppingCartItem> cartItems = Arrays.asList(testCartItem);
        
        when(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(1L, cartItemIds)).thenReturn(cartItems);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(Arrays.asList(testGoods));
        
        List<MallShoppingCartItemVO> result = mallShoppingCartService.getCartItemsForSettle(cartItemIds, 1L);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mallShoppingCartItemMapper, times(1)).selectByUserIdAndCartItemIds(1L, cartItemIds);
    }

    @Test
    public void testGetMyShoppingCartItemsPage() {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", 1L);
        params.put("page", 1);
        params.put("limit", 5);
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        
        List<MallShoppingCartItem> cartItems = Arrays.asList(testCartItem);
        when(mallShoppingCartItemMapper.findMyMallCartItems(pageUtil)).thenReturn(cartItems);
        when(mallShoppingCartItemMapper.getTotalMyMallCartItems(pageUtil)).thenReturn(1);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(Arrays.asList(testGoods));
        
        PageResult result = mallShoppingCartService.getMyShoppingCartItems(pageUtil);
        
        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        verify(mallShoppingCartItemMapper, times(1)).findMyMallCartItems(pageUtil);
        verify(mallShoppingCartItemMapper, times(1)).getTotalMyMallCartItems(pageUtil);
    }
}
