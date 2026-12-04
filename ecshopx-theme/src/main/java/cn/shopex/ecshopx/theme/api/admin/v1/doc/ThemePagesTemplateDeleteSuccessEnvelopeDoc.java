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
 * 仅 OpenAPI 文档；废弃模板成功信封（标准 ApiResult）。
 * 副作用：**软删除**——UPDATE pages_template SET deleted_at=当日零点（Asia/Shanghai）WHERE company_id+id+未删除；
 * 启用中（status=1）不可删（422「当前模板为启用状态，无法删除」）；成功后删除组件商品分组数据（groupKey=widget-{id}，goods 模块）。
 * **方法无 @Transactional**。DELETE 触发 @ShopLog。@Activated(routeAlias="pagestemplate.delete")。
 */
@Schema(name = "ThemePagesTemplateDeleteSuccessEnvelope")
public class ThemePagesTemplateDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ThemePagesTemplateDeleteSuccessDataDoc data;
}
