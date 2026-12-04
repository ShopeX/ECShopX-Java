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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增表单模板成功信封（标准 ApiResult，FormTemplateCreateService.createData）。
 * data=新增行 toRow 恒 14 键（status 缺省 1、distributor_id=0、created=updated=now；content/key_index JSON 解析）。
 * 副作用（@Transactional）：INSERT form_template + 多语言 addForNewFormTemplate（tem_name/content/header_link_title/header_bg_pic/header_title）。
 * POST 触发 @ShopLog。@Activated(routeAlias="selfhelp.template.add")。
 */
@Schema(name = "SelfserviceFormTemplateCreateSuccessEnvelope")
public class SelfserviceFormTemplateCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增行（恒 14 键）")
	public SelfserviceFormTemplateListRowDoc data;
}
