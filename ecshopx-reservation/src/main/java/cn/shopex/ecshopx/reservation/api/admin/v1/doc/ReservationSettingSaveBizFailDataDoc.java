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
 * 仅 OpenAPI 文档；保存预约的详细配置业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "ReservationSettingSaveBizFailData")
public class ReservationSettingSaveBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：必填批（「，」连接末尾带「，」）——预约模式必填 / 预约条件必填 / 预约时间间隔必填 / 最多可以提前的天数必填 /"
			+ " 最小为1 / 必是整数 / 预约短信通知提醒必须为整数 / 最少可以提前的分钟数 / 最小为30 / 必为整数 / 资源位名称必填 / 取消预约最少提前n分钟 / 预约限制必填；"
			+ "单条——取消预约最少提前分钟数必须为整数 / 取消预约提前分钟数必须大于最小可预约周期值 / 预约限制数据必须为整数 /"
			+ " 预约提醒通知时间不能为空・预约提醒通知时间必须为整数・预约提醒通知时间必须不小于 1（服务层 sms_delay）",
			example = "取消预约提前分钟数必须大于最小可预约周期值")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
