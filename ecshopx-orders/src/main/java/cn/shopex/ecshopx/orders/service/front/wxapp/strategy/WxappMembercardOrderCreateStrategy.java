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

package cn.shopex.ecshopx.orders.service.front.wxapp.strategy;

import cn.shopex.ecshopx.common.order.front.VipGradeWxappOrderCreatePort;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutReplaceService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotStatus;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCreateContext;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderTypeCreateStrategy;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component("wxappOrderTypeCreateMembercard")
public class WxappMembercardOrderCreateStrategy implements WxappOrderTypeCreateStrategy {

	private final VipGradeWxappOrderCreatePort vipGradeWxappOrderCreatePort;
	private final OrderCheckoutSnapshotService snapshotService;
	private final OrderCheckoutReplaceService replaceService;

	public WxappMembercardOrderCreateStrategy(
			VipGradeWxappOrderCreatePort vipGradeWxappOrderCreatePort,
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutReplaceService replaceService) {
		this.vipGradeWxappOrderCreatePort = vipGradeWxappOrderCreatePort;
		this.snapshotService = snapshotService;
		this.replaceService = replaceService;
	}

	@Override
	public Map<String, Object> create(WxappOrderCreateContext ctx) {
		Map<String, Object> paidPopup = abandonActiveFrontSnapshot(ctx);
		if (paidPopup != null) {
			return paidPopup;
		}
		return vipGradeWxappOrderCreatePort.createOrder(ctx.getParams());
	}

	private Map<String, Object> abandonActiveFrontSnapshot(WxappOrderCreateContext ctx) {
		if (snapshotService == null || replaceService == null || ctx == null) {
			return null;
		}
		Optional<OrderCheckoutSnapshot> active =
				snapshotService.findActive(
						ctx.getCompanyId(), ctx.getUserId(), OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		if (active == null || active.isEmpty()) {
			return null;
		}
		OrderCheckoutReplaceService.AbandonResult abandoned =
				replaceService.abandonForCreateFirst(active.get());
		if (abandoned != null && abandoned.needPopup()) {
			Map<String, Object> popup = new LinkedHashMap<>();
			popup.put("need_popup", true);
			popup.put(
					"old_order_id",
					abandoned.oldOrderId() == null ? "" : String.valueOf(abandoned.oldOrderId()));
			return popup;
		}
		return null;
	}

	@Override
	public Map<String, Object> getOrderTempInfo(WxappOrderCreateContext ctx) {
		return vipGradeWxappOrderCreatePort.getOrderTempInfo(ctx.getParams());
	}
}
