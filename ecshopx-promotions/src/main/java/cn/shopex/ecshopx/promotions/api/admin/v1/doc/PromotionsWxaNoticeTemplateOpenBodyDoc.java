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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开通小程序通知模版请求体（@FlexibleBody(required=false) Map；**query 优先，body 同名键回退**）。
 * company_id 以 Operator JWT 覆盖。is_open 仅字符串 true（trim 后精确 equals）为开通，其余一律关闭。
 */
@Schema(name = "PromotionsWxaNoticeTemplateOpenBody")
public class PromotionsWxaNoticeTemplateOpenBodyDoc {

	@Schema(description = "小程序模板名（**必填非空**；否则 422「template_name 必填」；与 scenes_name+company 定位行，查无 → 422「未查询到更新数据」——先调 GET /templates 建行）",
			example = "yykweishop", requiredMode = Schema.RequiredMode.REQUIRED)
	public String template_name;

	@Schema(description = "小程序 appid（**必填非空**；否则 422「wxapp_appid 必填」；用于微信第三方调用与 Redis 模板库键）",
			example = "wx1234567890abcdef", requiredMode = Schema.RequiredMode.REQUIRED)
	public String wxapp_appid;

	@Schema(description = "场景名（**必填非空**；否则 422「scenes_name 必填」；开通且无 template_id 时须在 13 场景定义内，否则 422「scenes_name 无效或不支持」）",
			example = "paymentSucc", requiredMode = Schema.RequiredMode.REQUIRED)
	public String scenes_name;

	@Schema(description = "开关（**必填非空**；否则 422「is_open 必填」；**trim 后精确等于字符串 true 才开通**，其他值（含 1）一律按关闭处理）",
			example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
	public String is_open;

	@Schema(description = "提前量（可选长整数，缺省 0；非数字静默 0；**>0 时写入 send_time_desc.value**（DB 原 JSON 非法 → 422「send_time_desc 格式非法」）；关闭且已有 template_id 分支忽略）",
			example = "60")
	public Object send_time;
}
