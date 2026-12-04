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
 * 仅 OpenAPI 文档；复制模板成功信封（标准 ApiResult）。data=新模板行恒 16 键（复用 Row schema；
 * **template_title=源标题+\"-复制\"；status/timer_status 等取实体默认（status=2 未启用）；template_content/lang 为 null**）。
 * 副作用（@Transactional）：INSERT pages_template（复制源基础字段）；按源模板查 weapp_setting
 * （template_name+pageName=index+version=v1.0.2+源模板ID，sort_by/id 升序）逐行复制装修配置
 * （**country-code 语言译文优先**；PHP 序列化编解码；插入后回写 params.id=新行ID；非 Map → 422「装修配置格式无效」）。
 * POST 触发 @ShopLog。@Activated(routeAlias="pagestemplate.copy")。
 */
@Schema(name = "ThemePagesTemplateCopySuccessEnvelope")
public class ThemePagesTemplateCopySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新模板行（恒 16 键，标题带 -复制 后缀）")
	public ThemePagesTemplateRowDoc data;
}
