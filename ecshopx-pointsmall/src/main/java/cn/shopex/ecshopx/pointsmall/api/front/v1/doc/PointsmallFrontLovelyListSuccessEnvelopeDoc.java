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

package cn.shopex.ecshopx.pointsmall.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；猜你喜欢商品列表成功信封（标准 ApiResult，pointsmall front ItemsController.getLovelyItemsList →
 * goods PointsmallItemsFrontListServiceImpl.lovelyList）。
 * 证据：lovelyList —— 固定过滤 item_id≠排除 ID/approve_status onsale,only_show/audit_status approved/
 * item_type=normal/is_default=true，goodsSort=1（销量 DESC）分页 1/10；
 * data 恒 4 键 {total_count,list,brand_list,cur}：行=默认分支行（复用 PointsmallFrontItemsNormalRow，
 * 含 goods_store 字符串追加；无分类名富化）；brand_list 无过滤维度；cur 默认货币（**无 tdk_data**）。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "PointsmallFrontLovelyListSuccessEnvelope")
public class PointsmallFrontLovelyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "猜你喜欢（恒 4 键；固定前 10 条销量降序）")
	public PointsmallFrontLovelyListDataDoc data;

	@Schema(name = "PointsmallFrontLovelyListData")
	public static class PointsmallFrontLovelyListDataDoc {

		@Schema(description = "过滤后全量计数", example = "30")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = PointsmallFrontItemsListSuccessEnvelopeDoc.PointsmallFrontItemsNormalRowDoc.class),
				arraySchema = @Schema(description = "商品行（默认分支同构；固定 10 条；itemName 覆写/多语言切片）"))
		public List<PointsmallFrontItemsListSuccessEnvelopeDoc.PointsmallFrontItemsNormalRowDoc> list;

		@Schema(description = "品牌筛选（无过滤维度）")
		public PointsmallFrontItemsListSuccessEnvelopeDoc.PointsmallFrontBrandListDoc brand_list;

		@Schema(description = "默认货币")
		public PointsmallFrontItemsListSuccessEnvelopeDoc.PointsmallFrontCurDoc cur;
	}
}