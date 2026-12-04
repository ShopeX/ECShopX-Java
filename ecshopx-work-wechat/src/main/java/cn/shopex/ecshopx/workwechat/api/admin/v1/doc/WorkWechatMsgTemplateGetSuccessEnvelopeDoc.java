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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；通知模板获取成功信封（标准 ApiResult）。
 * data 多态：company_id+templateId 无行 → []；命中 → 9 键行（见 WorkWechatMsgTemplateGetData）。只读，无写副作用。
 * @Activated(routeAlias="workwechat.message.template.get")；类级 DINGO/DINGO_422/unauthorized=true；GET 不触发类级 @ShopLog。
 */
@Schema(name = "WorkWechatMsgTemplateGetSuccessEnvelope")
public class WorkWechatMsgTemplateGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "无行 → 空数组；命中 → 9 键行（WorkWechatMsgTemplateGetData）")
	public Object data;
}
