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

package cn.shopex.ecshopx.orders.service.admin;

import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import org.springframework.stereotype.Service;

/**
 * 整单取消成功后按剩余未履约数量释放冻结库存与限购。不再回补账面库存。
 */
@Service
public class NormalOrderFullCancelItemStoreRestoreService {

	private final OrderCancelResourceReleaseService orderCancelResourceReleaseService;

	public NormalOrderFullCancelItemStoreRestoreService(
			OrderCancelResourceReleaseService orderCancelResourceReleaseService) {
		this.orderCancelResourceReleaseService = orderCancelResourceReleaseService;
	}

	/**
	 * @param supplierScope {@code >0} 时仅处理该供应商订单行；{@code 0} 处理整单。
	 */
	public void restoreOnCancelSuccess(long companyId, long orderId, long supplierScope) {
		orderCancelResourceReleaseService.cancelRemainingAndRelease(companyId, orderId, supplierScope);
	}

	/** 部分发货订单上取消剩余未发商品成功后，按剩余数量释放冻结。 */
	public void restoreRemainingUnshippedItemsOnCancelSuccess(long companyId, long orderId) {
		orderCancelResourceReleaseService.cancelRemainingAndRelease(companyId, orderId, 0L);
	}

	/** 平台自营子单取消成功时，仅处理 {@code supplier_id=0} 的商品行。 */
	public void restorePlatformSelfItemsOnCancelSuccess(long companyId, long orderId) {
		orderCancelResourceReleaseService.cancelPlatformSelfRemainingAndRelease(companyId, orderId);
	}
}
