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

package cn.shopex.ecshopx.goods.integration.order;

import cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleLimitReservationService;
import org.springframework.stereotype.Service;

@Service
public class PresaleLimitReservationPortImpl implements PresaleLimitReservationPort {

	private final GoodsPresaleLimitReservationService reservationService;

	public PresaleLimitReservationPortImpl(GoodsPresaleLimitReservationService reservationService) {
		this.reservationService = reservationService;
	}

	@Override
	public long sumActiveQty(long companyId, long userId, long goodsId) {
		return reservationService.sumActiveQty(companyId, userId, goodsId);
	}

	@Override
	public void ensureWithinLimit(long companyId, long userId, long goodsId, int limitNum, int requestedQty) {
		reservationService.ensureWithinLimit(companyId, userId, goodsId, limitNum, requestedQty);
	}

	@Override
	public void reserve(long companyId, long userId, long goodsId, long orderId, int qty) {
		reservationService.reserve(companyId, userId, goodsId, orderId, qty);
	}

	@Override
	public void consume(long companyId, long orderId) {
		reservationService.consume(companyId, orderId);
	}

	@Override
	public void release(long companyId, long orderId) {
		reservationService.release(companyId, orderId);
	}

	@Override
	public boolean hasUnreleased(long companyId, long orderId) {
		return reservationService.hasUnreleased(companyId, orderId);
	}

	@Override
	public int unreleasedQty(long companyId, long orderId) {
		return reservationService.unreleasedQty(companyId, orderId);
	}

	@Override
	public void releaseToRemainingQty(long companyId, long orderId, int remainingQty) {
		reservationService.releaseToRemainingQty(companyId, orderId, remainingQty);
	}
}