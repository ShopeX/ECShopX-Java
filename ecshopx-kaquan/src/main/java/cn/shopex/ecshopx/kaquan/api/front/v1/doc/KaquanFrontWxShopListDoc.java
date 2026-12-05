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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；微信门店分页（{@code WxShopsListForUserDiscountService.listShopsPoi} 5 键）。
 * 查询：company + expired_at>now；rel_shops_ids="all"/null → 全部门店，否则 IN 正 Long ids（空集 → wx_shop_id=-1 恒空）；
 * wx_shop_id DESC LIMIT 50。total/total_count 同值（Long 计数）；page 恒 1、pageSize 恒 50。
 */
@Schema(name = "KaquanFrontWxShopList", description = "微信门店分页 5 键")
public class KaquanFrontWxShopListDoc {

	@ArraySchema(arraySchema = @Schema(description = "门店行列表（wxShopId DESC，至多 50 条）"),
			schema = @Schema(implementation = KaquanFrontWxShopRowDoc.class))
	public List<KaquanFrontWxShopRowDoc> list;

	@Schema(description = "总条数（与 total_count 同值）", example = "2")
	public Long total;

	@Schema(description = "页码（恒 1）", example = "1")
	public Integer page;

	@Schema(description = "每页条数（恒 50）", example = "50")
	public Integer pageSize;

	@Schema(description = "总条数（与 total 同值）", example = "2")
	public Long total_count;
}