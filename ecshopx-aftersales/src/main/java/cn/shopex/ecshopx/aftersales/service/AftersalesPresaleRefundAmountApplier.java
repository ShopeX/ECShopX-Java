package cn.shopex.ecshopx.aftersales.service;

import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.common.order.presale.PresaleAftersalesRefundAllocator;
import cn.shopex.ecshopx.common.port.order.AftersalesPresaleRefundScopePort;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 定金预售同意退款：将后管改后的总额分摊到 deposit/tail 两张退款单（优先尾款；运费只落尾款）。
 */
@Service
public class AftersalesPresaleRefundAmountApplier {

	private final AftersalesRefundService aftersalesRefundService;
	private final AftersalesPresaleRefundScopePort aftersalesPresaleRefundScopePort;

	public AftersalesPresaleRefundAmountApplier(
			AftersalesRefundService aftersalesRefundService,
			AftersalesPresaleRefundScopePort aftersalesPresaleRefundScopePort) {
		this.aftersalesRefundService = aftersalesRefundService;
		this.aftersalesPresaleRefundScopePort = aftersalesPresaleRefundScopePort;
	}

	/**
	 * @param commonFields 除金额外的公共字段（status/channel/memo/update_time 等）
	 * @return 更新行数；非双节点时走整 bn 批量更新
	 */
	public int applyAgreedAmounts(
			long companyId,
			long orderId,
			long aftersalesBn,
			Integer refundFee,
			Integer refundPoint,
			Integer freight,
			Map<String, Object> commonFields) {
		List<AftersalesRefund> rows = aftersalesRefundService.listRefundsByAftersalesBn(companyId, aftersalesBn);
		if (rows.isEmpty()) {
			return 0;
		}
		AftersalesRefund depositRow = null;
		AftersalesRefund tailRow = null;
		for (AftersalesRefund r : rows) {
			String t = r.getPresaleNodeTypes() == null ? "" : r.getPresaleNodeTypes().trim();
			if ("deposit".equals(t)) {
				depositRow = r;
			} else if ("tail".equals(t)) {
				tailRow = r;
			}
		}
		if (depositRow == null || tailRow == null || rows.size() < 2) {
			Map<String, Object> fields = new LinkedHashMap<>(commonFields == null ? Map.of() : commonFields);
			if (refundFee != null) {
				fields.put("refund_fee", refundFee);
			}
			if (refundPoint != null) {
				fields.put("refund_point", refundPoint);
			}
			if (freight != null) {
				fields.put("freight", freight);
				fields.put("return_freight", freight != 0 ? 1 : 0);
			}
			return aftersalesRefundService.updateRefundByAftersalesKeys(companyId, aftersalesBn, fields);
		}

		int fee = refundFee != null ? refundFee : nz(depositRow.getRefundFee()) + nz(tailRow.getRefundFee());
		int point =
				refundPoint != null
						? refundPoint
						: nz(depositRow.getRefundPoint()) + nz(tailRow.getRefundPoint());
		int fr = freight != null ? freight : nz(tailRow.getFreight());

		int depositCashCap = nz(depositRow.getRefundFee());
		int depositPointCap = nz(depositRow.getRefundPoint());
		int tailCashCap = nz(tailRow.getRefundFee());
		int tailPointCap = nz(tailRow.getRefundPoint());
		var scope = aftersalesPresaleRefundScopePort.resolveScope(companyId, orderId);
		if (scope.isPresent()) {
			for (AftersalesPresaleRefundScopePort.NodeCap n : scope.get().nodes()) {
				if ("deposit".equals(n.nodeType())) {
					depositCashCap = n.cashCap();
					depositPointCap = n.pointCap();
				} else if ("tail".equals(n.nodeType())) {
					tailCashCap = n.cashCap();
					tailPointCap = n.pointCap();
				}
			}
		}

		List<PresaleAftersalesRefundAllocator.Slice> slices =
				PresaleAftersalesRefundAllocator.splitPreferTail(
						fee, point, fr, depositCashCap, depositPointCap, tailCashCap, tailPointCap, true, true);
		Map<String, PresaleAftersalesRefundAllocator.Slice> byType = new HashMap<>();
		for (PresaleAftersalesRefundAllocator.Slice s : slices) {
			byType.put(s.nodeType(), s);
		}
		int updated = 0;
		updated += updateOne(companyId, depositRow, byType.get("deposit"), commonFields);
		updated += updateOne(companyId, tailRow, byType.get("tail"), commonFields);
		return updated;
	}

	private int updateOne(
			long companyId,
			AftersalesRefund row,
			PresaleAftersalesRefundAllocator.Slice slice,
			Map<String, Object> commonFields) {
		if (row == null || row.getRefundBn() == null || slice == null) {
			return 0;
		}
		Map<String, Object> fields = new LinkedHashMap<>(commonFields == null ? Map.of() : commonFields);
		fields.put("refund_fee", slice.refundFee());
		fields.put("refund_point", slice.refundPoint());
		fields.put("freight", slice.freight());
		fields.put("return_freight", slice.returnFreight());
		return aftersalesRefundService.updateRefundByRefundBn(companyId, row.getRefundBn(), fields);
	}

	private static int nz(Integer v) {
		return v == null ? 0 : v;
	}
}
