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
 * 仅 OpenAPI 文档；短信模版详情业务/参数失败 data（message + status_code，无 code 键）。
 * status_code：400（tmpl_name 缺失，方法级 DINGO_400）/ 403（Prism 会话，仅非 OEM）。
 */
@Schema(name = "PromotionsSmsTemplateDetailBizFailData")
public class PromotionsSmsTemplateDetailBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：短信模板名称必填（**400**）/ 登录有误,请重新登录・请重新登录（Prism 会话，**403**，仅非 OEM）",
			example = "短信模板名称必填")
	public String message;

	@Schema(description = "嵌入状态码：400（参数）/ 403（Prism 会话）；HTTP 仍为 200", example = "400")
	public Integer status_code;
}
