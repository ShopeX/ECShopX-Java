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
 * 仅 OpenAPI 文档；获取表单模板详情成功信封（标准 ApiResult，FormTemplateDataInfoService.getDataInfo）。
 * data 双形态：命中 → 14 键行（复用列表行 schema；**多语言覆盖后 content 若为 JSON 字符串会再解析回结构化**）；
 * **id 空白/0/非数字/≤0、查无、他公司/公司空 → 空数组 []（不报错，不读多语言）**。只读。
 * @Activated(routeAlias="selfhelp.template.info")。
 */
@Schema(name = "SelfserviceFormTemplateInfoSuccessEnvelope")
public class SelfserviceFormTemplateInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "命中 → 14 键模板行；无效/查无/跨公司 → 空数组 []",
			oneOf = {SelfserviceFormTemplateListRowDoc.class, java.util.List.class})
	public Object data;
}
