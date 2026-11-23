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

import java.util.Optional;

/**
 * 预售订单售后退款上限（ECX-10653 / F-207 AC-005/007）。
 *
 * <p>已发货进入售后时：定金不可退的订单不得退还已支付定金，尾款及其他金额按现有售后规则处理；
 * 积分按定金/尾款节点已分摊快照退回，不按商品当前价格重算。
 */
public interface AftersalesPresaleRefundScopePort {

	/** 不做预售限制：非预售订单或未装配时的默认实现。 */
	AftersalesPresaleRefundScopePort NONE = (companyId, orderId) -> Optional.empty();

	/** 非预售订单返回 empty，售后按现有规则全额计算。 */
	Optional<PresaleRefundScope> resolveScope(long companyId, long orderId);

	/**
	 * @param refundableCash  本单可退现金上限（分），已扣除不可退定金
	 * @param refundablePoint 本单可退积分上限，取自节点分摊快照
	 * @param depositWithheld 是否扣留了定金（命中「定金不可退 + 已发货售后」）
	 */
	record PresaleRefundScope(
			int refundableCash,
			int refundablePoint,
			boolean depositWithheld,
			String nodeTypes) {
	}
}
