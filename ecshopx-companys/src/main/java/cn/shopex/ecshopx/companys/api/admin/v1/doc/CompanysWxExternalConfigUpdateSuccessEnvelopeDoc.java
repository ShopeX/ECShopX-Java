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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新外部小程序配置成功信封，对应
 * {@code ApiResult.ok(WxExternalConfigUpdateService.updateWxExternalConfig(...))}（:114-123）：
 * data 恒 7 键（与创建回显同组件）；wx_external_config_id/company_id 为字符串；
 * created_at/updated_at 为 Carbon 风格嵌套对象（updated_at 为服务端当前时间）。
 * 前置：配置行按 company_id + id 查无 → 422 未查询到更新数据；更新 0 行/重查空 → 同文案。
 * 副作用：wx_external_config 行 app_name/updated_at（条件 app_id/app_desc）更新。
 */
@Schema(name = "CompanysWxExternalConfigUpdateSuccessEnvelope")
public class CompanysWxExternalConfigUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后配置回显（恒 7 键，复用创建回显组件）")
	public CompanysWxExternalConfigCreateSuccessEnvelopeDoc.CompanysWxExternalConfigCreateDataDoc data;
}