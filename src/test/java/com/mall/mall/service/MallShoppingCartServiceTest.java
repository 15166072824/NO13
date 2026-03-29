package com.mall.mall.service;

import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.common.Constants;
import com.mall.mall.common.MallException;
import com.mall.mall.dao.MallGoodsMapper;
import com.mall.mall.dao.MallShoppingCartItemMapper;
import com.mall.mall.entity.MallGoods;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.service.impl.MallShoppingCartServiceImpl;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class MallShoppingCartServiceTest {

    @Mock
    private MallShoppingCartItemMapper mallShoppingCartItemMapper;

    @Mock
    private MallGoodsMapper mallGoodsMapper;

    @InjectMocks
    private MallShoppingCartServiceImpl mallShoppingCartService;

    private MallShoppingCartItem mockCartItem;
    private MallGoods mockGoods;
    private SaveCartItemParam saveCartItemParam;
    private UpdateCartItemParam updateCartItemParam;

    @BeforeEach
    void setUp() {
        // 初始化模拟购物项
        mockCartItem = new MallShoppingCartItem();
        mockCartItem.setCartItemId(1L);
        mockCartItem.setUserId(1L);
        mockCartItem.setGoodsId(1L);
        mockCartItem.setGoodsCount(2);
        mockCartItem.setCreateTime(new Date());
        mockCartItem.setUpdateTime(new Date());

        // 初始化模拟商品
        mockGoods = new MallGoods();
        mockGoods.setGoodsId(1L);
        mockGoods.setGoodsName("测试商品");
        mockGoods.setSellingPrice(100);
        mockGoods.setGoodsCoverImg("test.jpg");
        mockGoods.setStockNum(10);

        // 初始化保存参数
        saveCartItemParam = new SaveCartItemParam();
        saveCartItemParam.setGoodsId(1L);
        saveCartItemParam.setGoodsCount(2);

        // 初始化更新参数
        updateCartItemParam = new UpdateCartItemParam();
        updateCartItemParam.setCartItemId(1L);
        updateCartItemParam.setGoodsCount(3);
    }

    @Test
    void testSaveMallCartItem_Success() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong()))
                .willReturn(null);
        given(mallGoodsMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockGoods);
        given(mallShoppingCartItemMapper.selectCountByUserId(anyLong()))
                .willReturn(0);
        given(mallShoppingCartItemMapper.insertSelective(any(MallShoppingCartItem.class)))
                .willReturn(1);

        // 执行测试
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);

        // 验证结果
        assertEquals("success", result);
        verify(mallShoppingCartItemMapper, times(1))
                .insertSelective(any(MallShoppingCartItem.class));
    }

    @Test
    void testSaveMallCartItem_ItemAlreadyExists() {
        // 模拟Mapper行为，返回已存在的购物项
        given(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong()))
                .willReturn(mockCartItem);

        // 执行测试并验证异常
        assertThrows(MallException.class, () -> {
            mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);
        });
    }

    @Test
    void testSaveMallCartItem_GoodsNotExist() {
        // 模拟Mapper行为，商品不存在
        given(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong()))
                .willReturn(null);
        given(mallGoodsMapper.selectByPrimaryKey(anyLong()))
                .willReturn(null);

        // 执行测试
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);

        // 验证结果
        assertEquals("商品不存在！", result);
    }

    @Test
    void testSaveMallCartItem_ExceedItemLimit() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong()))
                .willReturn(null);
        given(mallGoodsMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockGoods);
        given(mallShoppingCartItemMapper.selectCountByUserId(anyLong()))
                .willReturn(0);

        // 设置超过限制的数量
        saveCartItemParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);

        // 执行测试
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);

        // 验证结果
        assertEquals("超出单个商品的最大购买数量！", result);
    }

    @Test
    void testSaveMallCartItem_ExceedTotalLimit() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(anyLong(), anyLong()))
                .willReturn(null);
        given(mallGoodsMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockGoods);
        given(mallShoppingCartItemMapper.selectCountByUserId(anyLong()))
                .willReturn(Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER + 1);

        // 执行测试
        String result = mallShoppingCartService.saveMallCartItem(saveCartItemParam, 1L);

        // 验证结果
        assertEquals("超出购物车最大容量！", result);
    }

    @Test
    void testUpdateMallCartItem_Success() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockCartItem);
        given(mallShoppingCartItemMapper.updateByPrimaryKeySelective(any(MallShoppingCartItem.class)))
                .willReturn(1);

        // 执行测试
        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);

        // 验证结果
        assertEquals("success", result);
        verify(mallShoppingCartItemMapper, times(1))
                .updateByPrimaryKeySelective(any(MallShoppingCartItem.class));
    }

    @Test
    void testUpdateMallCartItem_ItemNotExist() {
        // 模拟Mapper行为，购物项不存在
        given(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong()))
                .willReturn(null);

        // 执行测试
        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);

        // 验证结果
        assertEquals("未查询到记录！", result);
    }

    @Test
    void testUpdateMallCartItem_NotOwner() {
        // 模拟Mapper行为，购物项属于其他用户
        mockCartItem.setUserId(2L);
        given(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockCartItem);

        // 执行测试并验证异常
        assertThrows(MallException.class, () -> {
            mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);
        });
    }

    @Test
    void testUpdateMallCartItem_ExceedLimit() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockCartItem);

        // 设置超过限制的数量
        updateCartItemParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);

        // 执行测试
        String result = mallShoppingCartService.updateMallCartItem(updateCartItemParam, 1L);

        // 验证结果
        assertEquals("超出单个商品的最大购买数量！", result);
    }

    @Test
    void testGetMallCartItemById() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByPrimaryKey(anyLong()))
                .willReturn(mockCartItem);

        // 执行测试
        MallShoppingCartItem result = mallShoppingCartService.getMallCartItemById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getCartItemId());
        assertEquals(1L, result.getUserId());
    }

    @Test
    void testDeleteById_Success() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.deleteByPrimaryKey(anyLong()))
                .willReturn(1);

        // 执行测试
        Boolean result = mallShoppingCartService.deleteById(1L);

        // 验证结果
        assertTrue(result);
        verify(mallShoppingCartItemMapper, times(1)).deleteByPrimaryKey(1L);
    }

    @Test
    void testDeleteById_Failure() {
        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.deleteByPrimaryKey(anyLong()))
                .willReturn(0);

        // 执行测试
        Boolean result = mallShoppingCartService.deleteById(1L);

        // 验证结果
        assertFalse(result);
    }

    @Test
    void testGetMyShoppingCartItems() {
        // 准备测试数据
        List<MallShoppingCartItem> cartItems = Collections.singletonList(mockCartItem);
        List<MallGoods> goodsList = Collections.singletonList(mockGoods);

        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserId(anyLong()))
                .willReturn(cartItems);
        given(mallGoodsMapper.selectByPrimaryKeys(anyList()))
                .willReturn(goodsList);

        // 执行测试
        List<MallShoppingCartItemVO> result = mallShoppingCartService.getMyShoppingCartItems(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getCartItemId());
        assertEquals("测试商品", result.get(0).getGoodsName());
        assertEquals(100, result.get(0).getSellingPrice());
    }

    @Test
    void testGetCartItemsForSettle_Success() {
        // 准备测试数据
        List<Long> cartItemIds = Collections.singletonList(1L);
        List<MallShoppingCartItem> cartItems = Collections.singletonList(mockCartItem);
        List<MallGoods> goodsList = Collections.singletonList(mockGoods);

        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(anyLong(), anyList()))
                .willReturn(cartItems);
        given(mallGoodsMapper.selectByPrimaryKeys(anyList()))
                .willReturn(goodsList);

        // 执行测试
        List<MallShoppingCartItemVO> result = mallShoppingCartService.getCartItemsForSettle(cartItemIds, 1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getCartItemId());
    }

    @Test
    void testGetCartItemsForSettle_EmptyIds() {
        // 准备测试数据
        List<Long> cartItemIds = Collections.emptyList();

        // 执行测试并验证异常
        assertThrows(MallException.class, () -> {
            mallShoppingCartService.getCartItemsForSettle(cartItemIds, 1L);
        });
    }

    @Test
    void testGetCartItemsForSettle_EmptyItems() {
        // 准备测试数据
        List<Long> cartItemIds = Collections.singletonList(1L);

        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(anyLong(), anyList()))
                .willReturn(Collections.emptyList());

        // 执行测试并验证异常
        assertThrows(MallException.class, () -> {
            mallShoppingCartService.getCartItemsForSettle(cartItemIds, 1L);
        });
    }

    @Test
    void testGetCartItemsForSettle_InvalidIds() {
        // 准备测试数据
        List<Long> cartItemIds = Arrays.asList(1L, 2L);
        List<MallShoppingCartItem> cartItems = Collections.singletonList(mockCartItem);

        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(anyLong(), anyList()))
                .willReturn(cartItems);

        // 执行测试并验证异常
        assertThrows(MallException.class, () -> {
            mallShoppingCartService.getCartItemsForSettle(cartItemIds, 1L);
        });
    }

    @Test
    void testGetMyShoppingCartItems_Page() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        params.put("userId", 1L);
        params.put("page", 1);
        params.put("limit", Constants.SHOPPING_CART_PAGE_LIMIT);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        List<MallShoppingCartItem> cartItems = Collections.singletonList(mockCartItem);
        List<MallGoods> goodsList = Collections.singletonList(mockGoods);

        // 模拟Mapper行为
        given(mallShoppingCartItemMapper.findMallShoppingCartItemList(anyMap()))
                .willReturn(cartItems);
        given(mallShoppingCartItemMapper.getTotalMallShoppingCartItems(anyMap()))
                .willReturn(1);
        given(mallGoodsMapper.selectByPrimaryKeys(anyList()))
                .willReturn(goodsList);

        // 执行测试
        PageResult result = mallShoppingCartService.getMyShoppingCartItems(pageUtil);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals(1, result.getList().size());
    }
}
