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
 * 仅 OpenAPI 文档；更新短信模版成功信封（标准 ApiResult，SmsTemplateUpdateService.updateSmsTemplate）。
 * data 恒 1 键 status（Boolean true）。upsert：已有行 → UPDATE is_open（+content 可选；**OEM 数云还重写 send_time_desc=默认模板 JSON**，"
 * 默认缺失/序列化失败 → 422「模板配置异常」）；查无 → 按默认注册表 INSERT（sms_type/tmpl_type/tmpl_name/send_time_desc 取默认，"
 * content 缺省默认内容，created=now、updated=null）。本地写库；无第三方调用、无异步任务。PATCH 触发 @ShopLog。
 * @Activated(routeAlias="Promotions.sms.template.up")。
 */
@Schema(name = "PromotionsSmsTemplateUpdateSuccessEnvelope")
public class PromotionsSmsTemplateUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSmsTemplateUpdateDataDoc data;

	@Schema(name = "PromotionsSmsTemplateUpdateData")
	public static class PromotionsSmsTemplateUpdateDataDoc {

		@Schema(description = "更新成功，恒 true", example = "true")
		public Boolean status;
	}
}
