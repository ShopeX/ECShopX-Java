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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；疫情商品列表成功信封（标准 ApiResult，EpidemicItemsController.epidemicItemsList）。
 * 证据：{@code EpidemicItemsListService.listEpidemicItems}——data 恒 2 键 total_count（Long）+ list；
 * 过滤 company_id + is_epidemic=1（distributor_id>-1 时精确匹配）；total=0 → {total_count:0,list:[]}。
 * 行恒 14 键：6 个 DB 字段（item_id/company_id/store/item_bn/barcode/item_name）+ 驼峰镜像（itemId/itemName/itemBn/companyId）
 * + 常量（consumeType=""、item_main_cat_id=""、nospec=false、is_medicine=0）。
 * country_code 多语言覆盖 item_name 后 itemName 重新镜像。
 */
@Schema(name = "GoodsEpidemicItemsListSuccessEnvelope")
public class GoodsEpidemicItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public GoodsEpidemicItemsListDataDoc data;

	@Schema(name = "GoodsEpidemicItemsListData")
	public static class GoodsEpidemicItemsListDataDoc {

		@Schema(description = "总条数（Long；无命中恒 0）", example = "1")
		public Long total_count;

		@Schema(description = "疫情商品行（恒 14 键；无命中恒 []）")
		public List<GoodsEpidemicItemsListRowDoc> list;
	}

	@Schema(name = "GoodsEpidemicItemsListRow", description = "疫情商品行（恒 14 键）")
	public static class GoodsEpidemicItemsListRowDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "库存（可 null）", example = "100", nullable = true)
		public Integer store;

		@Schema(description = "商品编号（可 null）", example = "BN001", nullable = true)
		public String item_bn;

		@Schema(description = "商品条形码（可 null）", example = "", nullable = true)
		public String barcode;

		@Schema(description = "商品名称（可 null；按 country_code 多语言覆盖）", example = "口罩", nullable = true)
		public String item_name;

		@Schema(description = "商品 ID 驼峰镜像（同 item_id）", example = "101")
		public Long itemId;

		@Schema(description = "核销类型占位（恒空串）", example = "")
		public String consumeType;

		@Schema(description = "商品名称驼峰镜像（多语言覆盖后重新镜像 item_name）", example = "口罩")
		public String itemName;

		@Schema(description = "商品编号驼峰镜像（同 item_bn）", example = "BN001")
		public String itemBn;

		@Schema(description = "公司 ID 驼峰镜像（同 company_id）", example = "1")
		public Long companyId;

		@Schema(description = "主类目 ID 占位（恒空串）", example = "")
		public String item_main_cat_id;

		@Schema(description = "是否无规格占位（恒 false）", example = "false")
		public Boolean nospec;

		@Schema(description = "是否药品占位（恒 0）", example = "0")
		public Integer is_medicine;
	}
}