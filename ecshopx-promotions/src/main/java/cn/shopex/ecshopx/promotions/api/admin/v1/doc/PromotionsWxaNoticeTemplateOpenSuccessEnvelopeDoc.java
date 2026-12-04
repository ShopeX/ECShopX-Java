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
 * 仅 OpenAPI 文档；开通小程序通知模版成功信封（标准 ApiResult，WxaTemplateOpenService.openWxaTemplate）。
 * data 恒 1 键 status（Boolean true）。分支：关闭且已有 template_id → 微信 del 订阅模板（errmsg=ok 才清 template_id+Redis hdel；
 * 失败静默保留）；否则（开通/关闭无 id）→ 场景定义重写 content，开通且无 id → 微信 add（tid/kidList/sceneDesc）取 priTmplId 写 Redis hset；
 * send_time>0 覆盖 send_time_desc.value。末尾 is_open/updated 落库（@Transactional updateById，0 行 → 422）。
 * **HTTP 端口未启用（ecshopx.wechat.wxa.subscribe-template.http-enabled≠true，缺省 NoOp）：add → 422 配置提示；del → false 静默**。
 * PUT 触发 @ShopLog。@Activated(routeAlias="wechat.wxa.notice.templates.open")。
 */
@Schema(name = "PromotionsWxaNoticeTemplateOpenSuccessEnvelope")
public class PromotionsWxaNoticeTemplateOpenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsWxaNoticeTemplateOpenDataDoc data;

	@Schema(name = "PromotionsWxaNoticeTemplateOpenData")
	public static class PromotionsWxaNoticeTemplateOpenDataDoc {

		@Schema(description = "操作成功，恒 true", example = "true")
		public Boolean status;
	}
}
