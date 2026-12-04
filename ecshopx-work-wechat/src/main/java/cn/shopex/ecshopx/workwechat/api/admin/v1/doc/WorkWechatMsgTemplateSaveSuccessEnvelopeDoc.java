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
 * 仅 OpenAPI 文档；通知模板保存成功信封（标准 ApiResult）。
 * data 多态：全量分支 → upsert 后 9 键行（template_id/templateId 重复键，content 解码，见 WorkWechatMsgTemplateGetData）；
 * 部分更新分支 → **回显请求 5 键 params 原值（title/description/content/emphasis_first_item 可为 null，非 DB 行）**。
 * 副作用：全量 INSERT/UPDATE 或部分 UPDATE work_wechat_message_template（事务）。
 * @Activated(routeAlias="workwechat.message.template.save")；PUT 触发类级 @ShopLog；类级 DINGO/DINGO_422。
 */
@Schema(name = "WorkWechatMsgTemplateSaveSuccessEnvelope")
public class WorkWechatMsgTemplateSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "全量分支=9 键行（WorkWechatMsgTemplateGetData）；部分更新=请求 5 键回显（可含 null）")
	public Object data;
}
