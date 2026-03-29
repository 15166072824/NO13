package com.mall.mall;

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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MallShoppingCartServiceTest {

    @Mock
    private MallShoppingCartItemMapper mallShoppingCartItemMapper;

    @Mock
    private MallGoodsMapper mallGoodsMapper;

    @InjectMocks
    private MallShoppingCartServiceImpl mallShoppingCartService;

    private SaveCartItemParam saveCartItemParam;
    private UpdateCartItemParam updateCartItemParam;
    private MallShoppingCartItem mallShoppingCartItem;
    private MallGoods mallGoods;
    private Long userId = 1L;

    @BeforeEach
    void setUp() {
        saveCartItemParam = new SaveCartItemParam();
        saveCartItemParam.setGoodsId(100L);
        saveCartItemParam.setGoodsCount(2);

        updateCartItemParam = new UpdateCartItemParam();
        updateCartItemParam.setCartItemId(1L);
        updateCartItemParam.setGoodsCount(5);

        mallShoppingCartItem = new MallShoppingCartItem();
        mallShoppingCartItem.setCartItemId(1L);
        mallShoppingCartItem.setUserId(userId);
        mallShoppingCartItem.setGoodsId(100L);
        mallShoppingCartItem.setGoodsCount(2);
        mallShoppingCartItem.setCreateTime(new Date());
        mallShoppingCartItem.setUpdateTime(new Date());

        mallGoods = new MallGoods();
        mallGoods.setGoodsId(100L);
        mallGoods.setGoodsName("测试商品");
        mallGoods.setGoodsCoverImg("/test/img.jpg");
        mallGoods.setSellingPrice(100);
        mallGoods.setStockNum(100);
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 成功")
    void testSaveMallCartItem_Success() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong())).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(anyLong())).thenReturn(mallGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(anyLong())).thenReturn(0);
        when(mallShoppingCartItemMapper.insertSelective(any(MallShoppingCartItem.class))).thenReturn(1);

        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, userId);

        assertEquals(ServiceResultEnum.SUCCESS.getResult(), result);
        verify(mallShoppingCartItemMapper, times(1)).selectByUserIdAndGoodsId(eq(userId), eq(100L));
        verify(mallGoodsMapper, times(1)).selectByPrimaryKey(eq(100L));
        verify(mallShoppingCartItemMapper, times(1)).selectCountByUserId(eq(userId));
        verify(mallShoppingCartItemMapper, times(1)).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 商品已存在")
    void testSaveMallCartItem_ItemExist() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong())).thenReturn(mallShoppingCartItem);

        assertThrows(RuntimeException.class, () -> {
            mallShoppingCartService.saveMallCartItem(saveCartItemParam, userId);
        });

        verify(mallShoppingCartItemMapper, times(1)).selectByUserIdAndGoodsId(eq(userId), eq(100L));
        verify(mallGoodsMapper, never()).selectByPrimaryKey(anyLong());
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 商品不存在")
    void testSaveMallCartItem_GoodsNotExist() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong())).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(anyLong())).thenReturn(null);

        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, userId);

        assertEquals(ServiceResultEnum.GOODS_NOT_EXIST.getResult(), result);
        verify(mallShoppingCartItemMapper, times(1)).selectByUserIdAndGoodsId(eq(userId), eq(100L));
        verify(mallGoodsMapper, times(1)).selectByPrimaryKey(eq(100L));
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 数量小于1")
    void testSaveMallCartItem_CountLessThanOne() {
        saveCartItemParam.setGoodsCount(0);

        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong())).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(anyLong())).thenReturn(mallGoods);

        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, userId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 数量超出限制")
    void testSaveMallCartItem_CountLimit() {
        saveCartItemParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);

        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong())).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(anyLong())).thenReturn(mallGoods);

        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, userId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试添加商品到购物车 - 购物车商品总数超出限制")
    void testSaveMallCartItem_TotalLimit() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong())).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(anyLong())).thenReturn(mallGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(anyLong())).thenReturn(Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER + 1);

        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, userId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_TOTAL_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 成功")
    void testUpdateMallCartItem_Success() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong())).thenReturn(mallShoppingCartItem);
        when(mallShoppingCartItemMapper.updateByPrimaryKeySelective(any(MallShoppingCartItem.class))).thenReturn(1);

        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, userId);

        assertEquals(ServiceResultEnum.SUCCESS.getResult(), result);
        verify(mallShoppingCartItemMapper, times(1)).selectByPrimaryKey(eq(1L));
        verify(mallShoppingCartItemMapper, times(1)).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 购物项不存在")
    void testUpdateMallCartItem_NotExist() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong())).thenReturn(null);

        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, userId);

        assertEquals(ServiceResultEnum.DATA_NOT_EXIST.getResult(), result);
        verify(mallShoppingCartItemMapper, times(1)).selectByPrimaryKey(eq(1L));
        verify(mallShoppingCartItemMapper, never()).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 无权限")
    void testUpdateMallCartItem_Forbidden() {
        MallShoppingCartItem otherUserItem = new MallShoppingCartItem();
        otherUserItem.setCartItemId(1L);
        otherUserItem.setUserId(2L);

        when(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong())).thenReturn(otherUserItem);

        assertThrows(RuntimeException.class, () -> {
            mallShoppingCartService.updateMallCartItem(updateCartItemParam, userId);
        });

        verify(mallShoppingCartItemMapper, times(1)).selectByPrimaryKey(eq(1L));
        verify(mallShoppingCartItemMapper, never()).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试修改购物车商品数量 - 数量超出限制")
    void testUpdateMallCartItem_CountLimit() {
        updateCartItemParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);

        when(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong())).thenReturn(mallShoppingCartItem);

        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, userId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult(), result);
        verify(mallShoppingCartItemMapper, never()).updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 成功")
    void testDeleteById_Success() {
        when(mallShoppingCartItemMapper.deleteByPrimaryKey(anyLong())).thenReturn(1);

        Boolean result = mallShoppingCartService.deleteById(1L);

        assertTrue(result);
        verify(mallShoppingCartItemMapper, times(1)).deleteByPrimaryKey(eq(1L));
    }

    @Test
    @DisplayName("测试删除购物车商品 - 失败")
    void testDeleteById_Fail() {
        when(mallShoppingCartItemMapper.deleteByPrimaryKey(anyLong())).thenReturn(0);

        Boolean result = mallShoppingCartService.deleteById(1L);

        assertFalse(result);
        verify(mallShoppingCartItemMapper, times(1)).deleteByPrimaryKey(eq(1L));
    }

    @Test
    @DisplayName("测试获取购物项详情 - 成功")
    void testGetMallCartItemById_Success() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong())).thenReturn(mallShoppingCartItem);

        MallShoppingCartItem result = mallShoppingCartService.getMallCartItemById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getCartItemId());
        verify(mallShoppingCartItemMapper, times(1)).selectByPrimaryKey(eq(1L));
    }

    @Test
    @DisplayName("测试获取购物项详情 - 不存在")
    void testGetMallCartItemById_NotExist() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong())).thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            mallShoppingCartService.getMallCartItemById(1L);
        });

        verify(mallShoppingCartItemMapper, times(1)).selectByPrimaryKey(eq(1L));
    }

    @Test
    @DisplayName("测试获取我的购物车列表")
    void testGetMyShoppingCartItems() {
        List<MallShoppingCartItem> cartItems = Collections.singletonList(mallShoppingCartItem);
        List<MallGoods> goodsList = Collections.singletonList(mallGoods);

        when(mallShoppingCartItemMapper.selectByUserId(anyLong(), anyInt())).thenReturn(cartItems);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(goodsList);

        List<MallShoppingCartItemVO> result = mallShoppingCartService.getMyShoppingCartItems(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试商品", result.get(0).getGoodsName());
        verify(mallShoppingCartItemMapper, times(1)).selectByUserId(eq(userId), anyInt());
        verify(mallGoodsMapper, times(1)).selectByPrimaryKeys(anyList());
    }

    @Test
    @DisplayName("测试获取我的购物车列表 - 分页")
    void testGetMyShoppingCartItems_Page() {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("page", 1);
        params.put("limit", Constants.SHOPPING_CART_PAGE_LIMIT);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        List<MallShoppingCartItem> cartItems = Collections.singletonList(mallShoppingCartItem);
        List<MallGoods> goodsList = Collections.singletonList(mallGoods);

        when(mallShoppingCartItemMapper.findMyMallCartItems(any(PageQueryUtil.class))).thenReturn(cartItems);
        when(mallShoppingCartItemMapper.getTotalMyMallCartItems(any(PageQueryUtil.class))).thenReturn(1);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(goodsList);

        PageResult pageResult = mallShoppingCartService.getMyShoppingCartItems(pageUtil);

        assertNotNull(pageResult);
        assertEquals(1, pageResult.getTotalCount());
        verify(mallShoppingCartItemMapper, times(1)).findMyMallCartItems(any(PageQueryUtil.class));
        verify(mallShoppingCartItemMapper, times(1)).getTotalMyMallCartItems(any(PageQueryUtil.class));
        verify(mallGoodsMapper, times(1)).selectByPrimaryKeys(anyList());
    }

    @Test
    @DisplayName("测试获取结算商品列表")
    void testGetCartItemsForSettle() {
        List<Long> cartItemIds = Collections.singletonList(1L);
        List<MallShoppingCartItem> cartItems = Collections.singletonList(mallShoppingCartItem);
        List<MallGoods> goodsList = Collections.singletonList(mallGoods);

        when(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(anyLong(), anyList())).thenReturn(cartItems);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(goodsList);

        List<MallShoppingCartItemVO> result = mallShoppingCartService.getCartItemsForSettle(cartItemIds, userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试商品", result.get(0).getGoodsName());
        verify(mallShoppingCartItemMapper, times(1)).selectByUserIdAndCartItemIds(eq(userId), anyList());
        verify(mallGoodsMapper, times(1)).selectByPrimaryKeys(anyList());
    }

    @Test
    @DisplayName("测试获取结算商品列表 - 参数异常")
    void testGetCartItemsForSettle_ParamError() {
        List<Long> cartItemIds = Arrays.asList(1L, 2L);
        List<MallShoppingCartItem> cartItems = Collections.singletonList(mallShoppingCartItem);

        when(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(anyLong(), anyList())).thenReturn(cartItems);

        assertThrows(RuntimeException.class, () -> {
            mallShoppingCartService.getCartItemsForSettle(cartItemIds, userId);
        });

        verify(mallShoppingCartItemMapper, times(1)).selectByUserIdAndCartItemIds(eq(userId), anyList());
    }
}
