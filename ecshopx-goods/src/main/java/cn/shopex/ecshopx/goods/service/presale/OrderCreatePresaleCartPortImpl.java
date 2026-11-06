package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 预售购物车端口实现（ECX-10797 编排挂载，下单编排 → goods 预售分支）。
 *
 * <p>从 orderData.items 提取 goods_id + num；预售单判定 = 购物车商品的预售配置全部「进行中」；
 * 混购（预售+普通）与多商品预售均拒绝（预售商品请单独下单，与订单级快照/节点模型一致）。
 */
@Service
public class OrderCreatePresaleCartPortImpl implements OrderCreatePresaleCartPort {

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	private final OrderCreatePresalePortImpl presalePort;

	public OrderCreatePresaleCartPortImpl(
			GoodsPresaleConfigRepository presaleConfigRepository, OrderCreatePresalePortImpl presalePort) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.presalePort = presalePort;
	}

	@Override
	public boolean isPresaleCart(NormalOrderCreateParams p) {
		return firstPresaleGoods(p) != null;
	}

	@Override
	public void checkPresaleCart(NormalOrderCreateParams p) {
		Long goodsId = firstPresaleGoods(p);
		if (goodsId == null) {
			return;
		}
		// 事务前快速失败：仅做单商品/混购与数量基本校验；窗口/会员/限购/库存
		// 在事务内 lockPresaleStock 全量校验（同事务回滚保证不泄漏额度）
		assertSinglePresaleGoods(p);
		Map<Long, Integer> qty = extractQtyByItemId(p);
		if (qty.isEmpty()) {
			throw new ResourceException("购买数量不能为空");
		}
	}

	@Override
	public PresaleOrderContext lockPresaleStock(NormalOrderCreateParams p) {
		Long goodsId = firstPresaleGoods(p);
		if (goodsId == null) {
			throw new ResourceException("非预售购物车");
		}
		assertSinglePresaleGoods(p);
		return presalePort.preparePresaleOrder(
				new cn.shopex.ecshopx.common.order.normal.PresaleOrderPrepareParams(
						companyIdOf(p), userIdOf(p), goodsId, Map.copyOf(extractQtyByItemId(p)), idempotentKeyOf(p)));
	}

	@Override
	public Map<Long, Integer> extractQtyByItemId(NormalOrderCreateParams p) {
		Map<Long, Integer> qty = new LinkedHashMap<>();
		for (Map<?, ?> line : cartLineMaps(p)) {
			long itemId = longVal(line.get("item_id"));
			int num = intVal(line.get("num"));
			if (itemId > 0 && num > 0) {
				qty.merge(itemId, num, Integer::sum);
			}
		}
		return qty;
	}

	private Long firstPresaleGoods(NormalOrderCreateParams p) {
		Long presaleGoodsId = null;
		boolean hasPresale = false;
		boolean hasNormal = false;
		for (Map<?, ?> line : cartLineMaps(p)) {
			long goodsId = longVal(line.get("goods_id"));
			if (goodsId <= 0) {
				continue;
			}
			if (isActivePresale(companyIdOf(p), goodsId)) {
				hasPresale = true;
				presaleGoodsId = goodsId;
			} else {
				hasNormal = true;
			}
		}
		return hasPresale ? presaleGoodsId : null;
	}

	private void assertSinglePresaleGoods(NormalOrderCreateParams p) {
		for (Map<?, ?> line : cartLineMaps(p)) {
			long goodsId = longVal(line.get("goods_id"));
			if (goodsId > 0 && !isActivePresale(companyIdOf(p), goodsId)) {
				throw new ResourceException("预售商品请单独下单");
			}
		}
	}

	private boolean isActivePresale(long companyId, long goodsId) {
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		if (config == null || !Boolean.TRUE.equals(config.getEnabled()) || !"running".equals(config.getEndStatus())) {
			return false;
		}
		boolean deposit = "deposit".equals(config.getPresaleType());
		Integer end = deposit ? config.getDepositEnd() : config.getFullEnd();
		int now = (int) Instant.now().getEpochSecond();
		return end != null && end >= now;
	}

	private List<?> cartLines(NormalOrderCreateParams p) {
		Object items = p.getOrderData() == null ? null : p.getOrderData().get("items");
		return items instanceof List<?> list ? list : List.of();
	}

	private Iterable<? extends Map<?, ?>> cartLineMaps(NormalOrderCreateParams p) {
		List<?> lines = cartLines(p);
		List<Map<?, ?>> maps = new java.util.ArrayList<>();
		for (Object o : lines) {
			if (o instanceof Map<?, ?> m) {
				maps.add(m);
			}
		}
		return maps;
	}

	private long companyIdOf(NormalOrderCreateParams p) {
		Object v = p.getOrderData() == null ? null : p.getOrderData().get("company_id");
		return v instanceof Number n ? n.longValue() : 0L;
	}

	private long userIdOf(NormalOrderCreateParams p) {
		Object v = p.getOrderData() == null ? null : p.getOrderData().get("user_id");
		return v instanceof Number n ? n.longValue() : 0L;
	}

	private String idempotentKeyOf(NormalOrderCreateParams p) {
		Object v = p.getOrderData() == null ? null : p.getOrderData().get("order_id");
		return v == null ? null : String.valueOf(v);
	}

	private static long longVal(Object v) {
		return v instanceof Number n ? n.longValue() : 0L;
	}

	private static int intVal(Object v) {
		return v instanceof Number n ? n.intValue() : 0;
	}
}
