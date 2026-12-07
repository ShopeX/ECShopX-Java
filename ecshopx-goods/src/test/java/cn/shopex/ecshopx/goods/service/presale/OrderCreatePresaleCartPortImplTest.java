package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** 行上 goods_id 误用 item_id 时，应靠 items 表解析出真实 goods_id 以识别预售车。 */
@ExtendWith(MockitoExtension.class)
class OrderCreatePresaleCartPortImplTest {

	private static final long COMPANY_ID = 38L;
	private static final long ITEM_ID = 90001L;
	private static final long GOODS_ID = 7001L;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;
	@Mock OrderCreatePresalePortImpl presalePort;
	@Mock ItemsRepository itemsRepository;

	@Mock GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver;

	OrderCreatePresaleCartPortImpl port;

	@BeforeEach
	void setUp() {
		port = new OrderCreatePresaleCartPortImpl(
				presaleConfigRepository, presalePort, itemsRepository, goodsPresaleConfigGoodsIdResolver);
		when(goodsPresaleConfigGoodsIdResolver.resolveActiveConfigGoodsId(anyLong(), any())).thenReturn(0L);
	}

	@Test
	void isPresaleCart_resolvesGoodsIdFromItemWhenLineGoodsIdIsWrongSkuId() {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.getParams().put("company_id", COMPANY_ID);
		p.getOrderData().put("company_id", COMPANY_ID);
		p.getOrderData()
				.put("items", List.of(Map.of("item_id", ITEM_ID, "goods_id", ITEM_ID, "num", 1)));

		Items sku = new Items();
		sku.setGoodsId(GOODS_ID);
		when(itemsRepository.getByItemIdAndCompany(ITEM_ID, COMPANY_ID)).thenReturn(sku);

		GoodsPresaleConfig cfg = activeDepositConfig();
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(cfg);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, ITEM_ID)).thenReturn(null);

		assertThat(port.isPresaleCart(p)).isTrue();
		assertThat(port.firstPresaleGoodsId(p)).isEqualTo(GOODS_ID);
	}

	private static GoodsPresaleConfig activeDepositConfig() {
		GoodsPresaleConfig c = new GoodsPresaleConfig();
		c.setEnabled(true);
		c.setEndStatus("running");
		c.setPresaleType("deposit");
		c.setDepositEnd((int) (System.currentTimeMillis() / 1000L) + 3600);
		return c;
	}
}