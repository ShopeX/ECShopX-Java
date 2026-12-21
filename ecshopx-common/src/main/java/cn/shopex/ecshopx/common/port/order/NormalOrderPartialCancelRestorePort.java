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

/**
 * 普通订单部分取消通过后，恢复库存与关联促销数据（如总部/积分商城库存、拼团活动库存、限购与限时购购买量等）。
 */
public interface NormalOrderPartialCancelRestorePort {

	void partialCancelRestore(long companyId, long orderId, boolean onApprove);

	/**
	 * 审核通过时按本次售后单明细数量释放；{@code aftersalesBn} 用于读取本次审批数量。
	 */
	default void partialCancelRestore(long companyId, long orderId, boolean onApprove, long aftersalesBn) {
		partialCancelRestore(companyId, orderId, onApprove);
	}
}
