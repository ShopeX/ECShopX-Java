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
 * 仅 OpenAPI 文档；获取周日期 ForbiddenException data（message + status_code 403，HTTP 仍 200）。
 */
@Schema(name = "ReservationGetWeekdayForbiddenDingoData")
public class ReservationGetWeekdayForbiddenDingoDataDoc {

	@Schema(description = "错误文案（硬编码）：未激活（JWT company_id null/≤0）/ 未激活或者被禁止登入（公司查无/被禁用）/"
			+ " 帐号没有绑定角色，请联系管理员添加（staff 无角色）/ 您没有操作权限【work.shift.getweekday】（菜单校验失败；"
			+ "source=salesperson_workwechat 或 operator_type 空/admin（缺省不校验超管）放行）",
			example = "您没有操作权限【work.shift.getweekday】")
	public String message;

	@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
	public Integer status_code;
}
