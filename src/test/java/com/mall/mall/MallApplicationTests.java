package com.mall.mall;

import com.mall.mall.api.MallGoodsAPI;
import com.mall.mall.api.MallGoodsCategoryAPI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class MallApplicationTests {

	@Autowired(required = false)
	private MallGoodsAPI mallGoodsAPI;

	@Autowired(required = false)
	private MallGoodsCategoryAPI mallGoodsCategoryAPI;

	@Test
	void contextLoads() {
		assertNotNull(mallGoodsAPI, "MallGoodsAPI should be loaded");
		assertNotNull(mallGoodsCategoryAPI, "MallGoodsCategoryAPI should be loaded");
	}

}
