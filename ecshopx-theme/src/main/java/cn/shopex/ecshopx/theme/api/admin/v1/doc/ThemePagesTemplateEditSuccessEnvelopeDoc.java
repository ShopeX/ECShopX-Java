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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑模板成功信封（标准 ApiResult，data={status:true}）。
 * 副作用（@Transactional）：元信息分支 UPDATE 三字段；装修分支同步 weapp_setting（更新/新建/删除差集，PHP 序列化，默认语言译文同步）
 * + UPDATE template_content/element_edit_status；0 行 → 422「未查询到更新数据」。PUT 触发 @ShopLog。
 * @Activated(routeAlias="pagestemplate.edit")。
 */
@Schema(name = "ThemePagesTemplateEditSuccessEnvelope")
public class ThemePagesTemplateEditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ThemePagesTemplateEditSuccessDataDoc data;
}
