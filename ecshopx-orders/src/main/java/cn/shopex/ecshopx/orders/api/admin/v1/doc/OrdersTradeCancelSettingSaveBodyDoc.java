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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；取消订单配置保存请求体（TradeSettingController.setCancelSetting，merged=query/form+body，body 覆盖）。
 * 仅读 1 键 repeat_cancel（normalizeRepeatCancel:110-121）：**Boolean 原样；String 严格等于 "true"（区分大小写）才 true；
 * null/其他类型（含 Number/"1"）→ false**。缺失即保存 false（无必填校验，无 BadRequest 路径）。
 * 写入 Redis tradeCancelSetting:{sha1(companyId)}，仅存 repeat_cancel 单键（覆盖旧值全部键）。
 */
@Schema(name = "OrdersTradeCancelSettingSaveBody")
public class OrdersTradeCancelSettingSaveBodyDoc {

	@Schema(description = "是否允许重复取消（可选；Boolean 原样；字符串严格 \"true\" 才 true；缺失/null/其他类型〔含数字/\"1\"〕→ false）",
			example = "true")
	public Object repeat_cancel;
}