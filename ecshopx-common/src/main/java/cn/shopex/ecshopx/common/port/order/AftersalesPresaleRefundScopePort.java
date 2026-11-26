/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.common.port.order;

import java.util.List;
import java.util.Optional;

/**
 * 预售订单售后退款上限（ECX-10653 / F-207）。
 *
 * <p>已发货进入售后时：定金+尾款均可申请（不看 {@code deposit_refundable}）；
 * 积分按定金/尾款节点已分摊快照退回，不按商品当前价格重算。
 */
public interface AftersalesPresaleRefundScopePort {

	/** 不做预售限制：非预售订单或未装配时的默认实现。 */
	AftersalesPresaleRefundScopePort NONE = (companyId, orderId) -> Optional.empty();

	/** 非预售订单返回 empty，售后按现有规则全额计算。 */
	Optional<PresaleRefundScope> resolveScope(long companyId, long orderId);

	/**
	 * @param refundableCash  本单可退现金上限（分）
	 * @param refundablePoint 本单可退积分上限，取自节点分摊快照
	 * @param depositWithheld 历史字段：已发货售后恒为 false（定金必可申请）
	 * @param nodeTypes       逗号串，如 {@code deposit,tail} 或 {@code full}
	 * @param nodes           各节点封顶与 trade_id（定金预售双退款单用）
	 */
	record PresaleRefundScope(
			int refundableCash,
			int refundablePoint,
			boolean depositWithheld,
			String nodeTypes,
			List<NodeCap> nodes) {

		/** 兼容旧 4 参构造（无节点明细）。 */
		public PresaleRefundScope(
				int refundableCash, int refundablePoint, boolean depositWithheld, String nodeTypes) {
			this(refundableCash, refundablePoint, depositWithheld, nodeTypes, List.of());
		}
	}

	/** 单支付节点可退上限。 */
	record NodeCap(String nodeType, int cashCap, int pointCap, String tradeId) {}
}
