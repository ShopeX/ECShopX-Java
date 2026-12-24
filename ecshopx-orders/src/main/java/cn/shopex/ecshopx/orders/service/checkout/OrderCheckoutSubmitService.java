package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutSubmitService {

	private static final ObjectMapper FALLBACK_JSON = new ObjectMapper();

	private final OrderCheckoutSnapshotService snapshotService;
	private final OrderCheckoutResourceService resourceService;
	private final OrderCheckoutReplaceService replaceService;
	private final OrderValiditySettingRedisReadService validitySettingReadService;
	private final ObjectMapper objectMapper;

	public OrderCheckoutSubmitService(
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutResourceService resourceService,
			OrderCheckoutReplaceService replaceService,
			OrderValiditySettingRedisReadService validitySettingReadService,
			ObjectMapper objectMapper) {
		this.snapshotService = snapshotService;
		this.resourceService = resourceService;
		this.replaceService = replaceService;
		this.validitySettingReadService = validitySettingReadService;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> submitFront(
			long companyId,
			long userId,
			String payType,
			int totalFee,
			String paramsJson,
			String orderDataJson,
			String checkoutAction,
			Long oldOrderId) {
		if (OrderCheckoutReplaceService.CHECKOUT_ACTION_CONTINUE_PAY.equals(checkoutAction)) {
			return continuePaySubmit(
					companyId, userId, payType, totalFee, paramsJson, orderDataJson, oldOrderId);
		}
		Optional<OrderCheckoutSnapshot> active =
				snapshotService.findActive(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		if (active.isEmpty()) {
			return firstSubmit(
					companyId, userId, payType, totalFee, paramsJson, orderDataJson);
		}
		return resubmit(
				companyId,
				userId,
				payType,
				totalFee,
				paramsJson,
				orderDataJson,
				active.get());
	}

	private Map<String, Object> resubmit(
			long companyId,
			long userId,
			String payType,
			int totalFee,
			String paramsJson,
			String orderDataJson,
			OrderCheckoutSnapshot oldSnap) {
		if (OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(oldSnap.getStatus())) {
			throw new ResourceException("支付处理中，请稍后查询");
		}
		if (OrderCheckoutSnapshotStatus.TIMED_OUT.equals(oldSnap.getStatus())) {
			return firstSubmit(
					companyId, userId, payType, totalFee, paramsJson, orderDataJson);
		}
		Map<String, Object> currentPage =
				buildCurrentPage(payType, totalFee, paramsJson, orderDataJson);
		long snapshotIdBefore = oldSnap.getSnapshotId();
		boolean payFailedRetryable =
				OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE.equals(oldSnap.getStatus());

		OrderCheckoutReplaceService.ReplaceResult replaced =
				replaceService.repay(oldSnap, currentPage);
		if (replaced.needPopup()) {
			return paidPopupResponse(replaced.oldOrderId());
		}
		OrderCheckoutSnapshot snap = replaced.snapshot();
		boolean newFromReplace = snap.getSnapshotId() != snapshotIdBefore;
		if (payFailedRetryable && !newFromReplace) {
			try {
				resourceService.occupy(snap);
			} catch (RuntimeException ex) {
				snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
				throw ex;
			}
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAYING);
			snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		}
		if (newFromReplace) {
			snapshotService.voidTimedOutExcept(
					companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT, snap.getSnapshotId());
		}
		return buildSubmitResponse(snap);
	}

	private Map<String, Object> paidPopupResponse(Long oldOrderId) {
		Map<String, Object> popup = new LinkedHashMap<>();
		popup.put("need_popup", true);
		popup.put("old_order_id", oldOrderId == null ? "" : String.valueOf(oldOrderId));
		return popup;
	}

	private Map<String, Object> continuePaySubmit(
			long companyId,
			long userId,
			String payType,
			int totalFee,
			String paramsJson,
			String orderDataJson,
			Long oldOrderId) {
		long storedExpireAt =
				resolveContinuePayExpireAt(
						companyId,
						snapshotService.findActive(
								companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT));
		try {
			OrderCheckoutSnapshot snap =
					replaceService.createPayingSnapshotForContinuePay(
							companyId,
							userId,
							OrderCheckoutSnapshotStatus.SCOPE_FRONT,
							payType,
							totalFee,
							storedExpireAt,
							nullToEmpty(paramsJson),
							nullToEmpty(orderDataJson));
			snapshotService.voidTimedOutExcept(
					companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT, snap.getSnapshotId());
			return buildSubmitResponse(snap);
		} catch (ResourceException ex) {
			if (oldOrderId != null && oldOrderId > 0L) {
				return continuePayBlockedResponse(oldOrderId);
			}
			throw ex;
		}
	}

	private static Map<String, Object> continuePayBlockedResponse(long oldOrderId) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("old_order_id", String.valueOf(oldOrderId));
		out.put("checkout_continue_blocked", true);
		out.put("message", "上一笔已成交，当前修改因资源不足无法继续");
		return out;
	}

	private long resolveContinuePayExpireAt(long companyId, Optional<OrderCheckoutSnapshot> active) {
		long stored = readStoredExpireAt(active);
		if (stored > 0L) {
			return stored;
		}
		return OrderCheckoutSubmitExpireAtSupport.resolveSubmitExpireAtEpochSeconds(
				companyId, validitySettingReadService);
	}

	private static long readStoredExpireAt(Optional<OrderCheckoutSnapshot> active) {
		if (active.isEmpty()) {
			return 0L;
		}
		Long expireAt = active.get().getExpireAt();
		return expireAt != null && expireAt > 0L ? expireAt : 0L;
	}

	private Map<String, Object> buildCurrentPage(
			String payType, int totalFee, String paramsJson, String orderDataJson) {
		Map<String, Object> page = new LinkedHashMap<>();
		page.put("pay_type", payType);
		page.put("total_fee", totalFee);
		Map<String, Object> checkoutParams = parseJsonObject(paramsJson);
		if (!checkoutParams.isEmpty()) {
			page.put("checkout_params", checkoutParams);
		}
		mergeJsonInto(page, paramsJson);
		mergeJsonInto(page, orderDataJson);
		return page;
	}

	private void mergeJsonInto(Map<String, Object> target, String raw) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> parsed = mapper.readValue(raw, LinkedHashMap.class);
			if (parsed != null) {
				target.putAll(parsed);
			}
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	private Map<String, Object> firstSubmit(
			long companyId,
			long userId,
			String payType,
			int totalFee,
			String paramsJson,
			String orderDataJson) {
		long expireAt =
				OrderCheckoutSubmitExpireAtSupport.resolveSubmitExpireAtEpochSeconds(
						companyId, validitySettingReadService);
		OrderCheckoutSnapshot snap =
				snapshotService.createPayingSnapshot(
						companyId,
						userId,
						OrderCheckoutSnapshotStatus.SCOPE_FRONT,
						payType,
						totalFee,
						expireAt,
						nullToEmpty(paramsJson),
						nullToEmpty(orderDataJson));
		try {
			resourceService.occupy(snap);
		} catch (RuntimeException ex) {
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
			throw ex;
		}
		snapshotService.voidTimedOutExcept(
				companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT, snap.getSnapshotId());
		return buildSubmitResponse(snap);
	}

	private Map<String, Object> buildSubmitResponse(OrderCheckoutSnapshot snap) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_created", false);
		out.put("order_id", String.valueOf(snap.getReservedOrderId()));
		out.put("pay_type", snap.getPayType());
		out.put("total_fee", snap.getTotalFee());
		return out;
	}

	private Map<String, Object> parseJsonObject(String raw) {
		if (raw == null || raw.isBlank()) {
			return new LinkedHashMap<>();
		}
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> parsed = mapper.readValue(raw, LinkedHashMap.class);
			return parsed != null ? parsed : new LinkedHashMap<>();
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

}