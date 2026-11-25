package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.Cart;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** 购物车列表：进行中预售商品归入 invalid_cart。 */
class WxappH5CartListServicePresaleInvalidPartitionTest {

	@Test
	void shouldPartitionActivePresaleSkipsFastbuyOnly() {
		assertThat(WxappH5CartListService.shouldPartitionActivePresale("cart")).isTrue();
		assertThat(WxappH5CartListService.shouldPartitionActivePresale("offline")).isTrue();
		assertThat(WxappH5CartListService.shouldPartitionActivePresale(null)).isTrue();
		assertThat(WxappH5CartListService.shouldPartitionActivePresale("fastbuy")).isFalse();
		assertThat(WxappH5CartListService.shouldPartitionActivePresale(" fastbuy ")).isFalse();
	}

	@Test
	void moveActivePresaleCartLinesMovesMatchingGoodsToInvalid() {
		Map<String, Object> presale = line(11L, 9001L, 101L);
		Map<String, Object> normal = line(12L, 9002L, 102L);
		List<Map<String, Object>> valid = new ArrayList<>(List.of(presale, normal));
		List<Map<String, Object>> invalid = new ArrayList<>();
		List<Cart> invalidCarts = new ArrayList<>();
		Cart c11 = new Cart();
		c11.setCartId(11L);
		Map<Long, Cart> cartById = Map.of(11L, c11);

		WxappH5CartListService.moveActivePresaleCartLines(
				Set.of(9001L), valid, invalid, invalidCarts, cartById, Map.of());

		assertThat(valid).containsExactly(normal);
		assertThat(invalid).containsExactly(presale);
		assertThat(presale.get("is_presale")).isEqualTo(Boolean.TRUE);
		assertThat(invalidCarts).containsExactly(c11);
	}

	@Test
	void resolveCartLineGoodsIdFallsBackToSkuRow() {
		Map<String, Object> line = new LinkedHashMap<>();
		line.put("item_id", 55L);
		Map<String, Object> sku = new LinkedHashMap<>();
		sku.put("goods_id", 777L);
		long gid = WxappH5CartListService.resolveCartLineGoodsId(line, Map.of(55L, sku));
		assertThat(gid).isEqualTo(777L);
	}

	private static Map<String, Object> line(long cartId, long goodsId, long itemId) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("cart_id", cartId);
		m.put("goods_id", goodsId);
		m.put("item_id", itemId);
		return m;
	}
}
