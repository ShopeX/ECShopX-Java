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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 卡券详情成功信封（标准 ApiResult，front DiscountCardController.getDiscountCardDetail）。
 * 证据：{@code DiscountCardKaquanDetailLoadService.loadDetailForAdmin(companyId, cardId, "")}——
 * 不按店铺过滤；加载器聚合后控制器移除 user_tag_ids；**无 admin 展示层转换**（金额分原值、无 days/time_limit_type 派生）。
 * 查无卡券 → ResourceException「该优惠券已失效」（HTTP 200 嵌入 422，见 KaquanFrontCardDetailBizFailEnvelope）。只读。
 */
@Schema(name = "KaquanFrontCardDetailSuccessEnvelope")
public class KaquanFrontCardDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "卡券详情（83 键；库存原值语义；本端点（getCardDetail）控制器移除 user_tag_ids → 实际 82 键；rel_category_ids/item_category 仅存在分类关联时返回；用户券详情 card_info 复用本 schema 且保留 user_tag_ids）")
	public KaquanFrontCardDetailDataDoc data;
}