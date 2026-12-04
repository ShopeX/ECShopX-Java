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


package cn.shopex.ecshopx.ali.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付宝模板消息 data（AliTemplateMessageResponse DTO，恒 1 键 template_id 字符串数组）。
 * source_type 空白/未知 → []；7 枚举 → 场景组各自 Redis 模板命中项的 template_id（缺失 → 空串元素）。
 */
@Schema(name = "AliTemplateMessageData")
public class AliTemplateMessageDataDoc {

	@Schema(description = "模板 id 数组（按场景组顺序；模板存在但 template_id 缺失 → 空串元素）", example = "[\"tpl_payment_001\",\"tpl_delivery_001\"]")
	public java.util.List<String> template_id;
}
