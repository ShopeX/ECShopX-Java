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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信经营类目行，对应
 * {@code AdapayWxBusinessCategoryQueryService.getWxBusinessCatList}（5 键，
 * 按 merchant_type_name+business_category_id 去重）。
 */
@Schema(name = "AdapayWxBusinessCatRow", description = "微信经营类目行（5 键）")
public class AdapayWxBusinessCatRowDoc {

	@Schema(description = "类目记录 id（adapay_wx_business_category.id）", example = "1")
	public Long id;

	@Schema(description = "费率类型：01 线上 / 02 线下", example = "01")
	public String fee_type;

	@Schema(description = "费率类型名称", example = "标准费率线上")
	public String fee_type_name;

	@Schema(description = "商户种类名称（入驻接口 wx_category 传值）", example = "企业")
	public String merchant_type_name;

	@Schema(description = "微信经营类目 id", example = "756")
	public String business_category_id;
}