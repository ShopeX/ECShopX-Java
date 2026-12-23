package cn.shopex.ecshopx.promotions.service.seckill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SeckillRelGoodsListRowMapperFrozenTest {

	@Test
	void toRow_includesActivityStoreFrozen() {
		SeckillRelGoods e = new SeckillRelGoods();
		e.setSeckillId(1L);
		e.setItemId(2L);
		e.setCompanyId(38L);
		e.setActivityStore(10);
		e.setActivityStoreFrozen(3);
		e.setActivityEndTime(100);
		e.setActivityStartTime(1);
		e.setActivityReleaseTime(1);

		Map<String, Object> row = SeckillRelGoodsListRowMapper.toRow(e, 50, payload -> {});

		assertEquals(10, row.get("activity_store"));
		assertEquals(3, row.get("activity_store_frozen"));
	}
}
