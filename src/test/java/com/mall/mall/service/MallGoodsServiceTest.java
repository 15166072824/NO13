package com.mall.mall.service;

import com.mall.mall.api.vo.MallSearchGoodsVO;
import com.mall.mall.dao.MallGoodsMapper;
import com.mall.mall.entity.MallGoods;
import com.mall.mall.service.impl.MallGoodsServiceImpl;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MallGoodsServiceTest {

    @Mock
    private MallGoodsMapper goodsMapper;

    @InjectMocks
    private MallGoodsServiceImpl mallGoodsService;

    private MallGoods testGoods;

    @BeforeEach
    public void setUp() {
        testGoods = new MallGoods();
        testGoods.setGoodsId(1L);
        testGoods.setGoodsName("测试商品名称，这个名称很长，超过28个字符的长度限制");
        testGoods.setGoodsIntro("测试商品简介，这个简介也很长，超过30个字符的长度限制，用于测试");
        testGoods.setGoodsCoverImg("http://test.com/img.jpg");
        testGoods.setSellingPrice(100);
        testGoods.setGoodsSellStatus((byte) 1);
    }

    @Test
    public void testGetMallGoodsById() {
        when(goodsMapper.selectByPrimaryKey(1L)).thenReturn(testGoods);

        MallGoods result = mallGoodsService.getMallGoodsById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getGoodsId());
        assertEquals("测试商品名称，这个名称很长，超过28个字符的长度限制", result.getGoodsName());
    }

    @Test
    public void testGetMallGoodsByIdNotFound() {
        when(goodsMapper.selectByPrimaryKey(999L)).thenReturn(null);

        MallGoods result = mallGoodsService.getMallGoodsById(999L);

        assertNull(result);
    }

    @Test
    public void testSearchMallGoods() {
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", "测试");
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        List<MallGoods> goodsList = Collections.singletonList(testGoods);
        when(goodsMapper.findMallGoodsListBySearch(any(PageQueryUtil.class))).thenReturn(goodsList);
        when(goodsMapper.getTotalMallGoodsBySearch(any(PageQueryUtil.class))).thenReturn(1);

        PageResult result = mallGoodsService.searchMallGoods(pageUtil);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals(1, result.getList().size());

        MallSearchGoodsVO vo = (MallSearchGoodsVO) result.getList().get(0);
        assertEquals(1L, vo.getGoodsId());
        assertTrue(vo.getGoodsName().endsWith("..."));
        assertTrue(vo.getGoodsIntro().endsWith("..."));
    }

    @Test
    public void testSearchMallGoodsEmptyResult() {
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", "不存在");
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        when(goodsMapper.findMallGoodsListBySearch(any(PageQueryUtil.class))).thenReturn(new ArrayList<>());
        when(goodsMapper.getTotalMallGoodsBySearch(any(PageQueryUtil.class))).thenReturn(0);

        PageResult result = mallGoodsService.searchMallGoods(pageUtil);

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        assertTrue(result.getList().isEmpty());
    }
}
