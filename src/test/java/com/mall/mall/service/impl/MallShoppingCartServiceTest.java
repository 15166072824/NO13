package com.mall.mall.service.impl;

import com.mall.mall.api.param.SaveCartItemParam;
import com.mall.mall.api.param.UpdateCartItemParam;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.common.Constants;
import com.mall.mall.common.MallException;
import com.mall.mall.common.ServiceResultEnum;
import com.mall.mall.dao.MallGoodsMapper;
import com.mall.mall.dao.MallShoppingCartItemMapper;
import com.mall.mall.entity.MallGoods;
import com.mall.mall.entity.MallShoppingCartItem;
import com.mall.mall.service.MallShoppingCartService;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("购物车服务层测试")
public class MallShoppingCartServiceTest {

    @Mock
    private MallShoppingCartItemMapper mallShoppingCartItemMapper;

    @Mock
    private MallGoodsMapper mallGoodsMapper;

    @InjectMocks
    private MallShoppingCartServiceImpl mallShoppingCartService;

    private MallShoppingCartItem testCartItem;
    private SaveCartItemParam testSaveParam;
    private UpdateCartItemParam testUpdateParam;
    private MallGoods testGoods;
    private Long testUserId = 1L;
    private Long testGoodsId = 100L;
    private Long testCartItemId = 1L;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testCartItem = new MallShoppingCartItem();
        testCartItem.setCartItemId(testCartItemId);
        testCartItem.setUserId(testUserId);
        testCartItem.setGoodsId(testGoodsId);
        testCartItem.setGoodsCount(2);
        testCartItem.setCreateTime(new Date());
        testCartItem.setUpdateTime(new Date());

        testSaveParam = new SaveCartItemParam();
        testSaveParam.setGoodsId(testGoodsId);
        testSaveParam.setGoodsCount(2);

        testUpdateParam = new UpdateCartItemParam();
        testUpdateParam.setCartItemId(testCartItemId);
        testUpdateParam.setGoodsCount(3);

        testGoods = new MallGoods();
        testGoods.setGoodsId(testGoodsId);
        testGoods.setGoodsName("测试商品");
        testGoods.setGoodsCoverImg("test.jpg");
        testGoods.setSellingPrice(100);
    }

    @Test
    @DisplayName("测试添加购物车商品 - 成功场景")
    void testSaveMallCartItem_Success() {
        // 模拟没有已存在的购物项
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(null);
        // 模拟商品存在
        when(mallGoodsMapper.selectByPrimaryKey(testGoodsId)).thenReturn(testGoods);
        // 模拟当前购物项数量
        when(mallShoppingCartItemMapper.selectCountByUserId(testUserId)).thenReturn(5);
        // 模拟插入成功
        when(mallShoppingCartItemMapper.insertSelective(any(MallShoppingCartItem.class))).thenReturn(1);

        String result = mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId);

        assertEquals(ServiceResultEnum.SUCCESS.getResult(), result);
    }

    @Test
    @DisplayName("测试添加购物车商品 - 商品已存在")
    void testSaveMallCartItem_ItemExist() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(testCartItem);

        MallException exception = assertThrows(MallException.class,
                () -> mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId));

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_EXIST_ERROR.getResult(), exception.getMessage());
    }

    @Test
    @DisplayName("测试添加购物车商品 - 商品不存在")
    void testSaveMallCartItem_GoodsNotExist() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(testGoodsId)).thenReturn(null);

        String result = mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId);

        assertEquals(ServiceResultEnum.GOODS_NOT_EXIST.getResult(), result);
    }

    @Test
    @DisplayName("测试添加购物车商品 - 商品数量为0")
    void testSaveMallCartItem_NumberError() {
        testSaveParam.setGoodsCount(0);
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(testGoodsId)).thenReturn(testGoods);

        String result = mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_NUMBER_ERROR.getResult(), result);
    }

    @Test
    @DisplayName("测试添加购物车商品 - 超出单个商品数量限制")
    void testSaveMallCartItem_LimitNumberError() {
        testSaveParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(testGoodsId)).thenReturn(testGoods);

        String result = mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult(), result);
    }

    @Test
    @DisplayName("测试添加购物车商品 - 超出购物车总数限制")
    void testSaveMallCartItem_TotalNumberError() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(testGoodsId)).thenReturn(testGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(testUserId)).thenReturn(Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER + 1);

        String result = mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_TOTAL_NUMBER_ERROR.getResult(), result);
    }

    @Test
    @DisplayName("测试添加购物车商品 - 数据库插入失败")
    void testSaveMallCartItem_DBError() {
        when(mallShoppingCartItemMapper.selectByUserIdAndGoodsId(testUserId, testGoodsId)).thenReturn(null);
        when(mallGoodsMapper.selectByPrimaryKey(testGoodsId)).thenReturn(testGoods);
        when(mallShoppingCartItemMapper.selectCountByUserId(testUserId)).thenReturn(5);
        when(mallShoppingCartItemMapper.insertSelective(any(MallShoppingCartItem.class))).thenReturn(0);

        String result = mallShoppingCartService.saveMallCartItem(testSaveParam, testUserId);

        assertEquals(ServiceResultEnum.DB_ERROR.getResult(), result);
    }

    @Test
    @DisplayName("测试修改购物车商品 - 成功场景")
    void testUpdateMallCartItem_Success() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(testCartItem);
        when(mallShoppingCartItemMapper.updateByPrimaryKeySelective(any(MallShoppingCartItem.class))).thenReturn(1);

        String result = mallShoppingCartService.updateMallCartItem(testUpdateParam, testUserId);

        assertEquals(ServiceResultEnum.SUCCESS.getResult(), result);
    }

    @Test
    @DisplayName("测试修改购物车商品 - 购物项不存在")
    void testUpdateMallCartItem_NotExist() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(null);

        String result = mallShoppingCartService.updateMallCartItem(testUpdateParam, testUserId);

        assertEquals(ServiceResultEnum.DATA_NOT_EXIST.getResult(), result);
    }

    @Test
    @DisplayName("测试修改购物车商品 - 无权修改他人购物项")
    void testUpdateMallCartItem_Forbidden() {
        testCartItem.setUserId(2L); // 不同的用户ID
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(testCartItem);

        MallException exception = assertThrows(MallException.class,
                () -> mallShoppingCartService.updateMallCartItem(testUpdateParam, testUserId));

        assertEquals(ServiceResultEnum.REQUEST_FORBIDEN_ERROR.getResult(), exception.getMessage());
    }

    @Test
    @DisplayName("测试修改购物车商品 - 超出数量限制")
    void testUpdateMallCartItem_LimitNumberError() {
        testUpdateParam.setGoodsCount(Constants.SHOPPING_CART_ITEM_LIMIT_NUMBER + 1);
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(testCartItem);

        String result = mallShoppingCartService.updateMallCartItem(testUpdateParam, testUserId);

        assertEquals(ServiceResultEnum.SHOPPING_CART_ITEM_LIMIT_NUMBER_ERROR.getResult(), result);
    }

    @Test
    @DisplayName("测试修改购物车商品 - 数据库更新失败")
    void testUpdateMallCartItem_DBError() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(testCartItem);
        when(mallShoppingCartItemMapper.updateByPrimaryKeySelective(any(MallShoppingCartItem.class))).thenReturn(0);

        String result = mallShoppingCartService.updateMallCartItem(testUpdateParam, testUserId);

        assertEquals(ServiceResultEnum.DB_ERROR.getResult(), result);
    }

    @Test
    @DisplayName("测试根据ID获取购物项 - 成功场景")
    void testGetMallCartItemById_Success() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(testCartItem);

        MallShoppingCartItem result = mallShoppingCartService.getMallCartItemById(testCartItemId);

        assertNotNull(result);
        assertEquals(testCartItemId, result.getCartItemId());
    }

    @Test
    @DisplayName("测试根据ID获取购物项 - 不存在")
    void testGetMallCartItemById_NotExist() {
        when(mallShoppingCartItemMapper.selectByPrimaryKey(testCartItemId)).thenReturn(null);

        MallException exception = assertThrows(MallException.class,
                () -> mallShoppingCartService.getMallCartItemById(testCartItemId));

        assertEquals(ServiceResultEnum.DATA_NOT_EXIST.getResult(), exception.getMessage());
    }

    @Test
    @DisplayName("测试删除购物项")
    void testDeleteById() {
        when(mallShoppingCartItemMapper.deleteByPrimaryKey(testCartItemId)).thenReturn(1);

        Boolean result = mallShoppingCartService.deleteById(testCartItemId);

        assertTrue(result);
    }

    @Test
    @DisplayName("测试删除购物项 - 失败场景")
    void testDeleteById_Fail() {
        when(mallShoppingCartItemMapper.deleteByPrimaryKey(testCartItemId)).thenReturn(0);

        Boolean result = mallShoppingCartService.deleteById(testCartItemId);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试获取用户购物车列表")
    void testGetMyShoppingCartItems() {
        List<MallShoppingCartItem> cartItems = Collections.singletonList(testCartItem);
        when(mallShoppingCartItemMapper.selectByUserId(testUserId, Constants.SHOPPING_CART_ITEM_TOTAL_NUMBER)).thenReturn(cartItems);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(Collections.singletonList(testGoods));

        List<MallShoppingCartItemVO> result = mallShoppingCartService.getMyShoppingCartItems(testUserId);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testGoodsId, result.get(0).getGoodsId());
    }

    @Test
    @DisplayName("测试获取结算购物项")
    void testGetCartItemsForSettle() {
        List<Long> cartItemIds = Collections.singletonList(testCartItemId);
        List<MallShoppingCartItem> cartItems = Collections.singletonList(testCartItem);
        when(mallShoppingCartItemMapper.selectByUserIdAndCartItemIds(testUserId, cartItemIds)).thenReturn(cartItems);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(Collections.singletonList(testGoods));

        List<MallShoppingCartItemVO> result = mallShoppingCartService.getCartItemsForSettle(cartItemIds, testUserId);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("测试获取结算购物项 - 空列表")
    void testGetCartItemsForSettle_Empty() {
        List<Long> emptyList = Collections.emptyList();

        MallException exception = assertThrows(MallException.class,
                () -> mallShoppingCartService.getCartItemsForSettle(emptyList, testUserId));

        assertEquals("购物项不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("测试获取分页购物车列表")
    void testGetMyShoppingCartItems_Page() {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", testUserId);
        params.put("page", 1);
        params.put("limit", Constants.SHOPPING_CART_PAGE_LIMIT);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        List<MallShoppingCartItem> cartItems = Collections.singletonList(testCartItem);
        when(mallShoppingCartItemMapper.findMyMallCartItems(pageUtil)).thenReturn(cartItems);
        when(mallShoppingCartItemMapper.getTotalMyMallCartItems(pageUtil)).thenReturn(1);
        when(mallGoodsMapper.selectByPrimaryKeys(anyList())).thenReturn(Collections.singletonList(testGoods));

        PageResult result = mallShoppingCartService.getMyShoppingCartItems(pageUtil);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertFalse(((List<?>) result.getList()).isEmpty());
    }
}
