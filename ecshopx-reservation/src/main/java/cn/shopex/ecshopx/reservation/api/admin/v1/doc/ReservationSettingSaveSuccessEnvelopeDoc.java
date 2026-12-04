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
 * 仅 OpenAPI 文档；保存预约的详细配置成功信封（标准 ApiResult，ReservationSettingSaveService.saveSetting）。
 * **data 恒 1 键 status，值为服务层 5 键 Map**（id/company_id/time_interval/resource_name/max_limit_day，下划线键）。
 * 副作用：upsert reservation_setting（reservationNumLimit PHP 序列化；smsDelay 字符串化）+ 操作员日志（失败忽略）。
 * @Activated(routeAlias="reservation.setting.save")。
 */
@Schema(name = "ReservationSettingSaveSuccessEnvelope")
public class ReservationSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=服务层结果 Map）")
	public ReservationSettingSaveDataDoc data;

	@Schema(name = "ReservationSettingSaveData")
	public static class ReservationSettingSaveDataDoc {

		@Schema(description = "保存结果（恒 5 键，下划线命名）")
		public ReservationSettingSaveStatusDoc status;
	}

	@Schema(name = "ReservationSettingSaveStatus")
	public static class ReservationSettingSaveStatusDoc {

		@Schema(description = "配置 ID（insert 回填）", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "预约时间间隔（分钟）", example = "30")
		public Integer time_interval;

		@Schema(description = "资源位名称", example = "包厢")
		public String resource_name;

		@Schema(description = "最多可提前天数", example = "7")
		public Integer max_limit_day;
	}
}
