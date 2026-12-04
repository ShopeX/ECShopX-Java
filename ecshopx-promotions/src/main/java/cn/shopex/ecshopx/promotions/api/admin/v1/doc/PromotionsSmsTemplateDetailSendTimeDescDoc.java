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
 * 仅 OpenAPI 文档；send_time_desc 解析对象（DB JSON 字符串 readValue(Object)；默认分支为注册表 Map）。
 * 固定键证据 SmsDefaultTemplateRegistry.simpleDesc/mbDesc：tmpl_title/title（部分模板另有 variables 数组，如 member_birthday=[]）。
 * DB 非法 JSON/空白 → 整个 send_time_desc=null。其余键运行时透传。
 */
@Schema(name = "PromotionsSmsTemplateDetailSendTimeDesc")
public class PromotionsSmsTemplateDetailSendTimeDescDoc {

	@Schema(description = "模板标题（remark 来源）", example = "支付成功通知")
	public String tmpl_title;

	@Schema(description = "触发时机说明", example = "支付完成后触发")
	public String title;

	@Schema(description = "【条件键】变量列表（部分模板存在，如 member_birthday=[]）")
	public java.util.List<Object> variables;
}
