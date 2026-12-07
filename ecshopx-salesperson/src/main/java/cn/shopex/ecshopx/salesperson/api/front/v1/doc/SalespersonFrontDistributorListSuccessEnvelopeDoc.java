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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导购店铺列表成功信封（salesperson front
 * ShopSalespersonController.getDistributorDataList → SalespersonRelShopListService.getDistributorDataList
 * → buildRelShopList(includeTagname=false)）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", body)} —— **只有 data，无 code/msg**。
 *
 * <p>data 恒 **2 键 {total_count(Long), list}**；行恒 **9 键，且全部为字符串**，
 * **缺失值统一填「未知」**（不是 null/空串）。**本端点不输出 tagname**（那是 getRelShopList 分支）。
 *
 * <p>查询：shops_rel_salesperson 按 company_id + **store_type（缺省 distributor）** + salesperson_id；
 * {@code store_name} 非空时先按 distributor.name **LIKE %…%**（转义 \\ % _）取 ID 集合再 IN 过滤，
 * **无匹配时用 IN (0) 强制空结果**。**无 ORDER BY**。
 *
 * <p>**pageSize ≤0 → 不分页，返回全量**；page &lt;1 归一为 1。
 *
 * <p>副作用：无（只读 SELECT + Redis 读门店 logo 设置）。
 */
@Schema(
		name = "SalespersonFrontDistributorListSuccessEnvelope",
		description = "导购店铺列表成功信封（**外层只有 data**；data 2 键，行 9 键全字符串、缺失填「未知」）")
public class SalespersonFrontDistributorListSuccessEnvelopeDoc {

	@Schema(description = "店铺分页（恒 2 键）")
	public SalespersonFrontDistributorListDataDoc data;

	@Schema(name = "SalespersonFrontDistributorListData")
	public static class SalespersonFrontDistributorListDataDoc {

		@Schema(description = "关联行总数（分页前 count）", example = "2")
		public Long total_count;

		@Schema(description = "店铺行（9 键，全字符串；**无 ORDER BY**；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "店铺行（9 键，全字符串；无数据 → []）"),
				schema = @Schema(implementation = SalespersonFrontDistributorListRowDoc.class))
		public List<SalespersonFrontDistributorListRowDoc> list;
	}

	@Schema(name = "SalespersonFrontDistributorListRow", description = "导购店铺行（9 键，全部字符串）")
	public static class SalespersonFrontDistributorListRowDoc {

		@Schema(
				description = "展示店铺 ID（**字符串**）：store_type=shop 取 wx_shop_id，否则取 distributor_id；"
						+ "**取不到 → 「未知」**",
				example = "12")
		public String shop_id;

		@Schema(description = "导购员 ID（**字符串**；null → 「未知」）", example = "301")
		public String salesperson_id;

		@Schema(description = "公司 ID（**字符串**；null → 「未知」）", example = "38")
		public String company_id;

		@Schema(description = "关联门店类型（关联行原值；null → 空串）", example = "distributor")
		public String store_type;

		@Schema(description = "地址（店铺行 address；空白/缺失 → 「未知」）", example = "示例路 1 号")
		public String address;

		@Schema(description = "店铺名（店铺行 name；空白/缺失 → 「未知」）", example = "示例店铺")
		public String store_name;

		@Schema(description = "店铺（分销商）ID（**字符串**；空白/缺失 → 「未知」）", example = "12")
		public String distributor_id;

		@Schema(description = "店铺 logo（空白/缺失 → 「未知」）", example = "https://cdn.example.com/logo.png")
		public String shop_logo;

		@Schema(
				description = "营业时间（**store_type=shop 恒「未知」**；distributor 取店铺行 hour，空白 → 「未知」）",
				example = "09:00-18:00")
		public String hour;
	}
}