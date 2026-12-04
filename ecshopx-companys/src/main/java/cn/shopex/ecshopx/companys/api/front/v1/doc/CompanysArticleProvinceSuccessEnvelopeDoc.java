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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；文章省份成功信封（标准 ApiResult；**data 直接为省对象数组**）。
 * 来源：本租户文章 regions_id 分组 → 每行 JSON 数组首元素（动态省对象；空白/非法跳过；无 → []）。与列表 province_list 同源（buildProvinceListForCompany）。只读。
 */
@Schema(name = "CompanysArticleProvinceSuccessEnvelope")
public class CompanysArticleProvinceSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "省对象数组（regions_id JSON 首元素；动态键；无 → []）", example = "[]")
	public java.util.List<Object> data;
}
