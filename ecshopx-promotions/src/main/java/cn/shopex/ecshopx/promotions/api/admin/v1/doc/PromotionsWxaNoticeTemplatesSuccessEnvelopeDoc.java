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
 * 仅 OpenAPI 文档；小程序通知模版成功信封（标准 ApiResult，WxaTemplateOpenService.getWxaTemplateList）。
 * data 恒 1 键 list（场景键控 Map；**template_name 缺失/不在任何白名单 → 空对象 {}**）。
 * **GET 有写副作用**：DB 未覆盖的场景 → 读 Redis wxopen_template_library:{appid}:{库id} hash 取 template_id 后 INSERT 默认行（is_open=false）。
 * GET 不触发 @ShopLog。@Activated(routeAlias="wechat.wxa.notice.templates")。
 */
@Schema(name = "PromotionsWxaNoticeTemplatesSuccessEnvelope")
public class PromotionsWxaNoticeTemplatesSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsWxaNoticeTemplatesDataDoc data;

	@Schema(name = "PromotionsWxaNoticeTemplatesData")
	public static class PromotionsWxaNoticeTemplatesDataDoc {

		@Schema(description = "场景键控 Map（template_name 无匹配 → {}）")
		public PromotionsWxaNoticeTemplateListGroupedDoc list;
	}
}
