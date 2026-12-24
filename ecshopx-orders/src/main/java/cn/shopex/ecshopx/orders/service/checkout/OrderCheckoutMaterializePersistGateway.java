package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateMemberTaskExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePersistencePort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePostCommitPort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutMaterializeService.OrderPersistGateway;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreatePrePersistEnrichmentService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderMarkdownApplyService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.resource.OrderRulePoolSplitPersister;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OrderCheckoutMaterializePersistGateway implements OrderPersistGateway {

	private final NormalOrderPointDeductFormatter normalOrderPointDeductFormatter;
	private final NormalOrderMarkdownApplyService normalOrderMarkdownApplyService;
	private final NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService;
	private final OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort;
	private final OrderCreatePersistencePort orderCreatePersistencePort;
	private final OrderCreateGroupsExtendPort orderCreateGroupsExtendPort;
	private final OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort;
	private final OrderCreatePostCommitPort orderCreatePostCommitPort;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderRulePoolSplitPersister orderRulePoolSplitPersister;
	private final ObjectMapper objectMapper;
	private final NormalOrdersMapper normalOrdersMapper;

	public OrderCheckoutMaterializePersistGateway(
			NormalOrderPointDeductFormatter normalOrderPointDeductFormatter,
			NormalOrderMarkdownApplyService normalOrderMarkdownApplyService,
			NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService,
			OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort,
			OrderCreatePersistencePort orderCreatePersistencePort,
			OrderCreateGroupsExtendPort orderCreateGroupsExtendPort,
			OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort,
			OrderCreatePostCommitPort orderCreatePostCommitPort,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderRulePoolSplitPersister orderRulePoolSplitPersister,
			ObjectMapper objectMapper,
			NormalOrdersMapper normalOrdersMapper) {
		this.normalOrderPointDeductFormatter = normalOrderPointDeductFormatter;
		this.normalOrderMarkdownApplyService = normalOrderMarkdownApplyService;
		this.normalOrderCreatePrePersistEnrichmentService = normalOrderCreatePrePersistEnrichmentService;
		this.orderCreateMemberTaskExtendPort = orderCreateMemberTaskExtendPort;
		this.orderCreatePersistencePort = orderCreatePersistencePort;
		this.orderCreateGroupsExtendPort = orderCreateGroupsExtendPort;
		this.orderCreateEmployeePurchaseExtendPort = orderCreateEmployeePurchaseExtendPort;
		this.orderCreatePostCommitPort = orderCreatePostCommitPort;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderRulePoolSplitPersister = orderRulePoolSplitPersister;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
		this.normalOrdersMapper = normalOrdersMapper;
	}

	@Override
	public void persistReservedOrder(OrderCheckoutSnapshot snap) {
		long companyId = snap.getCompanyId() == null ? 0L : snap.getCompanyId();
		long orderId = snap.getReservedOrderId() == null ? 0L : snap.getReservedOrderId();
		if (orderId > 0L && findNormalOrder(companyId, orderId) != null) {
			return;
		}
		NormalOrderCreateParams p = paramsFromSnapshot(snap);
		p.getParams().put(OrderCheckoutMaterializeFlags.CHECKOUT_SNAPSHOT_STOCK_FROZEN, Boolean.TRUE);
		normalOrderPointDeductFormatter.applyIfNeeded(p);
		normalOrderMarkdownApplyService.applyIfMarkdownPresent(p);
		normalOrderCreatePrePersistEnrichmentService.applyBeforePersist(p);
		orderCreateMemberTaskExtendPort.applyBeforePersist(p);
		orderCreatePersistencePort.persistOrder(p);
		orderCreateGroupsExtendPort.applyAfterOrderInsert(p);
		orderCreateEmployeePurchaseExtendPort.applyAfterOrderInsert(p);
		List<OrderResourceLine> lines = orderResourceLineFactory.fromCreateParams(p);
		orderRulePoolSplitPersister.persist(companyId, orderId, lines);
		orderCreatePostCommitPort.runAfterOrderInsert(p);
	}

	private NormalOrders findNormalOrder(long companyId, long orderId) {
		return normalOrdersMapper.selectOne(
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.last("LIMIT 1"));
	}

	private NormalOrderCreateParams paramsFromSnapshot(OrderCheckoutSnapshot snap) {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		mergeJson(snap.getParamsJson(), p.getParams());
		mergeJson(snap.getOrderDataJson(), p.getOrderData());
		p.getOrderData().put("order_id", snap.getReservedOrderId());
		p.getOrdersInsertResult().put("order_id", snap.getReservedOrderId());
		p.getOrdersInsertResult().put("company_id", snap.getCompanyId());
		p.getOrdersInsertResult().put("user_id", snap.getUserId());
		return p;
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