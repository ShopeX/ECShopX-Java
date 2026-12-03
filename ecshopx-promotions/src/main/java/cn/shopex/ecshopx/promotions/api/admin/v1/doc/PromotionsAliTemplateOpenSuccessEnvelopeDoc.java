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
 * 仅 OpenAPI 文档；开通阿里通知模版成功信封（**标准 ApiResult**，AliTemplateController.openAliTemplate）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（AliTemplateOpenService → AliOpenTemplateLibraryRedisAccessor）：
 * is_open=true → Redis SET aliopen_template_library:{companyId}:{scenesName} = {template_id,send_time}；
 * is_open=false → Redis DEL 同键（关闭）。**scenes_name 不校验场景枚举**（任意键可写）；
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="wechat.wxa.notice.templates.open")。
 */
@Schema(name = "PromotionsAliTemplateOpenSuccessEnvelope")
public class PromotionsAliTemplateOpenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsAliTemplateOpenDataDoc data;

	@Schema(name = "PromotionsAliTemplateOpenData")
	public static class PromotionsAliTemplateOpenDataDoc {

		@Schema(description = "开通/关闭成功，恒 true", example = "true")
		public Boolean status;
	}
}