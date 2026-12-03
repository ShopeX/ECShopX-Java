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
 * 仅 OpenAPI 文档；SKU 行 type_labels 元素（ItemsSkuListAssembler:78-88，恒 11 键，数值字符串化）。
 */
@Schema(name = "PromotionsMarketingInfoSkuTypeLabel")
public class PromotionsMarketingInfoSkuTypeLabelDoc {

	@Schema(description = "SKU ID（字符串）", example = "101")
	public String itemId;

	@Schema(description = "类型标签 ID（字符串）", example = "1")
	public String labelId;

	@Schema(description = "标签名", example = "服务")
	public String labelName;

	@Schema(description = "标签价（原值）", example = "")
	public Object labelPrice;

	@Schema(description = "数量类型（原值）", example = "")
	public Object numType;

	@Schema(description = "数量（字符串）", example = "1")
	public String num;

	@Schema(description = "是否不限数量（原值）", example = "")
	public Object isNotLimitNum;

	@Schema(description = "限时（字符串）", example = "null")
	public String limitTime;

	@Schema(description = "公司 ID（字符串）", example = "1")
	public String companyId;

	@Schema(description = "创建时间（原值）", example = "")
	public Object created;

	@Schema(description = "更新时间（原值）", example = "")
	public Object updated;

}
