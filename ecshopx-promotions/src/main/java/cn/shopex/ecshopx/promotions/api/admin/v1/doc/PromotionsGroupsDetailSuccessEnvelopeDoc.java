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
 * 仅 OpenAPI 文档；拼团详情成功信封（标准 ApiResult，PromotionGroupsActivityController.getPromotionGroupsActivityDetail）。
 * data 恒 25 键（assembler 24 + goods），见 PromotionsGroupsDetailRow。
 * 只查 disabled=false；查无 → 嵌入 422「拼团活动不存在」（硬编码中文，不走 MessageSource）。
 * 副作用：无（只读 + 多语言/商品详情 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.groups.detail")。
 */
@Schema(name = "PromotionsGroupsDetailSuccessEnvelope")
public class PromotionsGroupsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情行（恒 25 键）")
	public PromotionsGroupsDetailRowDoc data;
}