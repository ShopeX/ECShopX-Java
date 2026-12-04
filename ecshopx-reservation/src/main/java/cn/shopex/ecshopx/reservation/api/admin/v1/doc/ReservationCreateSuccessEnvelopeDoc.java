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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商家主动占用资源位成功信封（标准 ApiResult，ReservationCreateService.createReservation）。
 * data 恒 1 键 status（Boolean true）。副作用：INSERT reservation_record（num 恒 1；status=system/success；to_shop_time=日期+时段合成秒）；
 * 事件 event:260 ReservationFinishEvent（postdata/result/setting_data）；reservation_notice 模板已开通 → 预约通知短信 job；
 * gotoShop_notice 已开通 → 到店提醒短信延迟 job（to_shop_time − smsDelay 小时）；**job:71 ReservationExpireCancel 延迟队列
 * （to_shop_time+7200−now，default 队列）**；写操作员日志（失败忽略）。POST 触发显式日志。@Activated(routeAlias="reservation.create")。
 */
@Schema(name = "ReservationCreateSuccessEnvelope")
public class ReservationCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ReservationCreateDataDoc data;

	@Schema(name = "ReservationCreateData")
	public static class ReservationCreateDataDoc {

		@Schema(description = "占用成功，恒 true", example = "true")
		public Boolean status;
	}
}
