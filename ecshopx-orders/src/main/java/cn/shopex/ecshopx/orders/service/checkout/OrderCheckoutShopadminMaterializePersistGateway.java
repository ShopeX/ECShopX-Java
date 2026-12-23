package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutMaterializeService.OrderPersistGateway;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.ShopadminNormalOrderCreateTransactionalRunner;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OrderCheckoutShopadminMaterializePersistGateway implements OrderPersistGateway {

	private final NormalOrdersMapper normalOrdersMapper;
	private final ShopadminNormalOrderCreateTransactionalRunner shopadminTransactionalRunner;
	private final ObjectMapper objectMapper;

	public OrderCheckoutShopadminMaterializePersistGateway(
			NormalOrdersMapper normalOrdersMapper,
			ShopadminNormalOrderCreateTransactionalRunner shopadminTransactionalRunner,
			ObjectMapper objectMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.shopadminTransactionalRunner = shopadminTransactionalRunner;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
	}

	@Override
	public void persistReservedOrder(OrderCheckoutSnapshot snap) {
		long companyId = snap.getCompanyId() == null ? 0L : snap.getCompanyId();
		long orderId = snap.getReservedOrderId() == null ? 0L : snap.getReservedOrderId();
		if (companyId <= 0L || orderId <= 0L) {
			return;
		}
		if (findNormalOrder(companyId, orderId) != null) {
			return;
		}
		shopadminTransactionalRunner.persistPreparedSnapshot(stateFromSnapshot(snap), true);
	}

	private NormalOrders findNormalOrder(long companyId, long orderId) {
		return normalOrdersMapper.selectOne(
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.last("LIMIT 1"));
	}

	private NormalOrderCreateState stateFromSnapshot(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = new NormalOrderCreateState();
		mergeJson(snap.getParamsJson(), state.getParams());
		mergeJson(snap.getOrderDataJson(), state.getOrderData());
		long orderId = snap.getReservedOrderId() == null ? 0L : snap.getReservedOrderId();
		state.getOrderData().put("order_id", orderId);
		return state;
	}

	private void mergeJson(String raw, Map<String, Object> target) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		try {
			Map<String, Object> parsed =
					objectMapper.readValue(raw, new TypeReference<LinkedHashMap<String, Object>>() {});
			if (parsed != null) {
				target.putAll(parsed);
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Invalid checkout snapshot JSON", ex);
		}
	}
}